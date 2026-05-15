package com.digitallocker.controller;

import com.digitallocker.model.Document;
import com.digitallocker.model.User;
import com.digitallocker.service.DocumentService;
import com.digitallocker.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Admin Controller - Provides admin-level endpoints for managing users and documents.
 * Only accessible by users with ADMIN role.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentService documentService;

    /**
     * GET /api/admin/dashboard
     * Get admin dashboard statistics.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!isAdmin(session)) {
            response.put("success", false);
            response.put("message", "Access denied - Admin only");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        response.put("success", true);
        response.put("totalUsers", userService.getUserCount());
        response.put("totalDocuments", documentService.getDocumentCount());
        response.put("tamperedDocuments", documentService.getTamperedCount());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/admin/users
     * List all registered users.
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getAllUsers(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!isAdmin(session)) {
            response.put("success", false);
            response.put("message", "Access denied - Admin only");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        List<User> users = userService.getAllUsers();
        List<Map<String, Object>> userList = new ArrayList<>();

        for (User user : users) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getName());
            userMap.put("email", user.getEmail());
            userMap.put("role", user.getRole());
            userMap.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
            userList.add(userMap);
        }

        response.put("success", true);
        response.put("users", userList);
        response.put("count", users.size());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/admin/documents
     * List all documents across all users.
     */
    @GetMapping("/documents")
    public ResponseEntity<Map<String, Object>> getAllDocuments(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!isAdmin(session)) {
            response.put("success", false);
            response.put("message", "Access denied - Admin only");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        List<Document> documents = documentService.getAllDocuments();
        List<Map<String, Object>> docList = new ArrayList<>();

        for (Document doc : documents) {
            Map<String, Object> docMap = new HashMap<>();
            docMap.put("id", doc.getId());
            docMap.put("userId", doc.getUserId());
            docMap.put("fileName", doc.getFileName());
            docMap.put("fileType", doc.getFileType());
            docMap.put("fileSize", doc.getFileSize());
            // hashValue intentionally omitted — not exposed to frontend
            docMap.put("uploadDate", doc.getUploadDate() != null ? doc.getUploadDate().toString() : null);
            docMap.put("tampered", doc.getTampered());
            docMap.put("status", doc.getTampered() ? "TAMPERED" : "SECURE");

            // Get user name
            userService.getUserById(doc.getUserId()).ifPresent(user -> docMap.put("userName", user.getName()));

            docList.add(docMap);
        }

        response.put("success", true);
        response.put("documents", docList);
        response.put("count", documents.size());

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/admin/tampered
     * List all tampered documents.
     */
    @GetMapping("/tampered")
    public ResponseEntity<Map<String, Object>> getTamperedDocuments(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!isAdmin(session)) {
            response.put("success", false);
            response.put("message", "Access denied - Admin only");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        List<Document> tamperedDocs = documentService.getTamperedDocuments();
        List<Map<String, Object>> docList = new ArrayList<>();

        for (Document doc : tamperedDocs) {
            Map<String, Object> docMap = new HashMap<>();
            docMap.put("id", doc.getId());
            docMap.put("userId", doc.getUserId());
            docMap.put("fileName", doc.getFileName());
            // hashValue intentionally omitted — not exposed to frontend
            docMap.put("uploadDate", doc.getUploadDate() != null ? doc.getUploadDate().toString() : null);
            docMap.put("status", "TAMPERED");

            userService.getUserById(doc.getUserId()).ifPresent(user -> docMap.put("userName", user.getName()));

            docList.add(docMap);
        }

        response.put("success", true);
        response.put("documents", docList);
        response.put("count", tamperedDocs.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Check if the current session user has ADMIN role.
     */
    private boolean isAdmin(HttpSession session) {
        Object user = session.getAttribute("user");
        String role = (String) session.getAttribute("userRole");
        return user != null && "ADMIN".equals(role);
    }
}
