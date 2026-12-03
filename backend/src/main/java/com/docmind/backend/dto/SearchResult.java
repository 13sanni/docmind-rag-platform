package com.docmind.backend.dto;

import java.util.UUID;

public record SearchResult(String content, UUID documentId, String filename, Integer chunkIndex) { }
