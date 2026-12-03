package com.docmind.backend.dto;

import java.util.List;

public record ChatResponse(String answer, List<SourceCitation> sources, String conversationId) {
	public record SourceCitation(String documentId, String filename, Integer chunkIndex) { }
}
