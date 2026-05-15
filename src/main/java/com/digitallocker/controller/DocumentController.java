package com.digitallocker.controller;

import com.digitallocker.model.Document;
import com.digitallocker.service.DocumentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * Document Controller - Handles document upload, download, listing, and tamper verification.
 * All endpoints are protected by session-based access control.
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    /**
     * POST /api/documents/upload
     * Upload a new document. Generates SHA-256 hash and stores metadata.
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("application/pdf")
                && !contentType.equals("image/jpeg")
                && !contentType.equals("image/png")
                && !contentType.equals("application/msword")
                && !contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))) {
            response.put("success", false);
            response.put("message", "Only PDF, Word, JPG, and PNG files are allowed");
            return ResponseEntity.badRequest().body(response);
        }

        if (file.isEmpty()) {
            response.put("success", false);
            response.put("message", "File is empty");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            Document document = documentService.uploadDocument(file, userId);

            response.put("success", true);
            response.put("message", "Document uploaded successfully!");
            response.put("document", buildDocumentMap(document));
            // hashValue intentionally NOT included — not exposed to frontend

            return ResponseEntity.ok(response);

        } catch (IOException | NoSuchAlgorithmException e) {
            response.put("success", false);
            response.put("message", "Upload failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /api/documents/list
     * List all documents for the logged-in user.
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> listDocuments(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<Document> documents = documentService.getDocumentsByUserId(userId);
        List<Map<String, Object>> docList = new ArrayList<>();

        for (Document doc : documents) {
            docList.add(buildDocumentMap(doc));
        }

        response.put("success", true);
        response.put("documents", docList);
        response.put("count", documents.size());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/documents/verify/{id}
     * Verify document integrity using SHA-256 tamper detection.
     * Step 1: Read current file → Step 2: Generate SHA-256 → Step 3: Compare with stored hash
     * Step 4: Return SECURE or TAMPERED result.
     */
    @GetMapping("/verify/{id}")
    public ResponseEntity<Map<String, Object>> verifyDocument(
            @PathVariable Long id,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Optional<Document> docOpt = documentService.getDocumentById(id);
        if (docOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Document not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Document document = docOpt.get();

        // Verify ownership (unless admin)
        String role = (String) session.getAttribute("userRole");
        if (!document.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            response.put("success", false);
            response.put("message", "Access denied - This document does not belong to you");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            boolean isIntact = documentService.verifyDocumentIntegrity(document);

            response.put("success", true);
            response.put("intact", isIntact);
            response.put("status", isIntact ? "SECURE" : "TAMPERED");
            response.put("message", isIntact
                    ? "✅ Document is secure - No tampering detected"
                    : "⚠️ TAMPERING DETECTED - Document hash mismatch!");
            // Hash values are NOT sent to the frontend for security

            return ResponseEntity.ok(response);

        } catch (IOException | NoSuchAlgorithmException e) {
            response.put("success", false);
            response.put("message", "Verification failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /api/documents/download/{id}
     * Download a document file.
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadDocument(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Optional<Document> docOpt = documentService.getDocumentById(id);
        if (docOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Document document = docOpt.get();

        // Verify ownership
        String role = (String) session.getAttribute("userRole");
        if (!document.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            Path filePath = Paths.get(document.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(document.getFileType()))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + document.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PUT /api/documents/update/{id}
     * Update (replace) an existing document with a new file version.
     * Generates new SHA-256 hash and replaces the old file.
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<Map<String, Object>> updateDocument(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.equals("application/pdf")
                && !contentType.equals("image/jpeg")
                && !contentType.equals("image/png")
                && !contentType.equals("application/msword")
                && !contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))) {
            response.put("success", false);
            response.put("message", "Only PDF, Word, JPG, and PNG files are allowed");
            return ResponseEntity.badRequest().body(response);
        }

        if (file.isEmpty()) {
            response.put("success", false);
            response.put("message", "File is empty");
            return ResponseEntity.badRequest().body(response);
        }

        Optional<Document> docOpt = documentService.getDocumentById(id);
        if (docOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Document not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Document document = docOpt.get();

        // Verify ownership
        String role = (String) session.getAttribute("userRole");
        if (!document.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            response.put("success", false);
            response.put("message", "Access denied - This document does not belong to you");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            Document updatedDoc = documentService.updateDocument(document, file);

            response.put("success", true);
            response.put("message", "Document updated successfully! New SHA-256 hash generated.");
            response.put("document", buildDocumentMap(updatedDoc));

            return ResponseEntity.ok(response);
        } catch (IOException | NoSuchAlgorithmException e) {
            response.put("success", false);
            response.put("message", "Update failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * GET /api/documents/view/{id}
     * View a document inline in the browser (PDF/Image viewer).
     * The frontend performs integrity verification via /verify endpoint before calling this.
     */
    @GetMapping("/view/{id}")
    public ResponseEntity<?> viewDocument(
            @PathVariable Long id,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Optional<Document> docOpt = documentService.getDocumentById(id);
        if (docOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Document document = docOpt.get();

        // Verify ownership (unless admin)
        String role = (String) session.getAttribute("userRole");
        if (!document.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            Path filePath = Paths.get(document.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                // Return file for inline viewing (Content-Disposition: inline)
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(document.getFileType()))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\"" + document.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /api/documents/delete/{id}
     * Delete a document.
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteDocument(
            @PathVariable Long id,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            response.put("success", false);
            response.put("message", "Unauthorized - Please login first");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Optional<Document> docOpt = documentService.getDocumentById(id);
        if (docOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Document not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Document document = docOpt.get();

        // Verify ownership
        String role = (String) session.getAttribute("userRole");
        if (!document.getUserId().equals(userId) && !"ADMIN".equals(role)) {
            response.put("success", false);
            response.put("message", "Access denied");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {
            documentService.deleteDocument(id);

            response.put("success", true);
            response.put("message", "Document deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Delete failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Build a map representation of a Document for JSON response.
     * NOTE: hashValue is intentionally excluded from the response
     *       for security purposes. Hash is only used for backend verification.
     */
    private Map<String, Object> buildDocumentMap(Document doc) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", doc.getId());
        map.put("fileName", doc.getFileName());
        map.put("fileType", doc.getFileType());
        map.put("fileSize", doc.getFileSize());
        // hashValue intentionally omitted — not exposed to frontend
        map.put("uploadDate", doc.getUploadDate() != null ? doc.getUploadDate().toString() : null);
        map.put("tampered", doc.getTampered());
        map.put("status", doc.getTampered() ? "TAMPERED" : "SECURE");
        return map;
    }
}
