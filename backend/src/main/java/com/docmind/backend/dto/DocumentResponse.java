package com.docmind.backend.dto;

import com.docmind.backend.entity.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(UUID id, String filename, String contentType, long fileSize,
		DocumentStatus status, Integer totalPages, Integer totalChunks, Instant createdAt, Instant updatedAt) { }
