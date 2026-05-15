package com.digitallocker.repository;

import com.digitallocker.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Document Repository - Data access layer for Document entity.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByUserId(Long userId);

    List<Document> findByTampered(Boolean tampered);

    long countByUserId(Long userId);

    long countByTampered(Boolean tampered);
}
