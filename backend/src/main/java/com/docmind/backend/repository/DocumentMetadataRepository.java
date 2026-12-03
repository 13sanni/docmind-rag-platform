package com.docmind.backend.repository;

import com.docmind.backend.entity.DocumentMetadata;
import com.docmind.backend.entity.DocumentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, UUID> {
	List<DocumentMetadata> findByStatus(DocumentStatus status);
	List<DocumentMetadata> findByUser_IdOrderByCreatedAtDesc(Long userId);
	Optional<DocumentMetadata> findByIdAndUser_Id(UUID id, Long userId);
	long deleteByIdAndUser_Id(UUID id, Long userId);
}
