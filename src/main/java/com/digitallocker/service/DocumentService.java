package com.digitallocker.service;

import com.digitallocker.model.Document;
import com.digitallocker.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;

/**
 * Document Service - Business logic for document operations.
 * Handles file upload, SHA-256 hashing, storage, and tamper detection.
 */
@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * Upload a document: save file to disk and persist metadata with SHA-256 hash.
     */
    public Document uploadDocument(MultipartFile file, Long userId) throws IOException, NoSuchAlgorithmException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir, String.valueOf(userId));
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename to avoid conflicts
        String originalFilename = file.getOriginalFilename();
        String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;
        Path filePath = uploadPath.resolve(uniqueFilename);

        // Save file to disk
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Generate SHA-256 hash of the uploaded file
        String hashValue = generateSHA256Hash(filePath);

        // Create document record
        Document document = new Document();
        document.setUserId(userId);
        document.setFileName(originalFilename);
        document.setFilePath(filePath.toString());
        document.setFileType(file.getContentType());
        document.setFileSize(file.getSize());
        document.setHashValue(hashValue);
        document.setTampered(false);

        return documentRepository.save(document);
    }

    /**
     * Get all documents for a specific user.
     */
    public List<Document> getDocumentsByUserId(Long userId) {
        return documentRepository.findByUserId(userId);
    }

    /**
     * Get a specific document by ID.
     */
    public Optional<Document> getDocumentById(Long documentId) {
        return documentRepository.findById(documentId);
    }

    /**
     * Verify document integrity by recalculating SHA-256 hash and comparing.
     * Returns true if the document is intact, false if tampered.
     */
    public boolean verifyDocumentIntegrity(Document document) throws IOException, NoSuchAlgorithmException {
        Path filePath = Paths.get(document.getFilePath());

        if (!Files.exists(filePath)) {
            // File missing - considered tampered
            document.setTampered(true);
            documentRepository.save(document);
            return false;
        }

        // Recalculate SHA-256 hash
        String currentHash = generateSHA256Hash(filePath);

        // Compare with stored hash
        boolean isIntact = currentHash.equals(document.getHashValue());

        // Always update tampered flag based on current verification result
        document.setTampered(!isIntact);
        documentRepository.save(document);

        return isIntact;
    }

    /**
     * Get all tampered documents (Admin function).
     */
    public List<Document> getTamperedDocuments() {
        return documentRepository.findByTampered(true);
    }

    /**
     * Get all documents (Admin function).
     */
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    /**
     * Get document statistics.
     */
    public long getDocumentCount() {
        return documentRepository.count();
    }

    /**
     * Get tampered document count.
     */
    public long getTamperedCount() {
        return documentRepository.countByTampered(true);
    }

    /**
     * Update an existing document: replace file on disk and recalculate SHA-256 hash.
     * The old file is deleted and the new file replaces it. Tampered flag is reset.
     */
    public Document updateDocument(Document existingDoc, MultipartFile newFile) throws IOException, NoSuchAlgorithmException {
        // Delete old file from disk
        Path oldFilePath = Paths.get(existingDoc.getFilePath());
        if (Files.exists(oldFilePath)) {
            Files.delete(oldFilePath);
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir, String.valueOf(existingDoc.getUserId()));
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = newFile.getOriginalFilename();
        String uniqueFilename = System.currentTimeMillis() + "_" + originalFilename;
        Path newFilePath = uploadPath.resolve(uniqueFilename);

        // Save new file to disk
        Files.copy(newFile.getInputStream(), newFilePath, StandardCopyOption.REPLACE_EXISTING);

        // Generate new SHA-256 hash
        String newHash = generateSHA256Hash(newFilePath);

        // Update document record
        existingDoc.setFileName(originalFilename);
        existingDoc.setFilePath(newFilePath.toString());
        existingDoc.setFileType(newFile.getContentType());
        existingDoc.setFileSize(newFile.getSize());
        existingDoc.setHashValue(newHash);
        existingDoc.setTampered(false); // Reset tampered flag on legitimate update

        return documentRepository.save(existingDoc);
    }

    /**
     * Delete a document by ID.
     */
    public void deleteDocument(Long documentId) throws IOException {
        Optional<Document> docOpt = documentRepository.findById(documentId);
        if (docOpt.isPresent()) {
            Document doc = docOpt.get();
            // Delete file from disk
            Path filePath = Paths.get(doc.getFilePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
            // Delete record from database
            documentRepository.delete(doc);
        }
    }

    /**
     * Generate SHA-256 hash of a file.
     * This is the core cryptographic function for tamper detection.
     */
    public String generateSHA256Hash(Path filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }

        return hexString.toString();
    }
}
