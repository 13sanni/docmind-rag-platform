package com.docmind.backend.repository;

import com.docmind.backend.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {
	List<DocumentChunk> findByDocument_IdOrderByChunkIndexAsc(UUID documentId);
	long deleteByDocument_Id(UUID documentId);
}
