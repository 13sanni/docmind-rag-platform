package com.docmind.backend.service;

import com.docmind.backend.dto.SearchRequest;
import com.docmind.backend.dto.SearchResult;
import com.docmind.backend.entity.User;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SemanticSearchService {
	private final VectorStore vectorStore;
	public SemanticSearchService(VectorStore vectorStore) { this.vectorStore = vectorStore; }

	public List<SearchResult> search(SearchRequest request, User user) {
		var aiRequest = org.springframework.ai.vectorstore.SearchRequest.builder().query(request.query().strip())
				.topK(request.resultCount()).similarityThreshold(0.2)
				.filterExpression("userId == " + user.getId()).build();
		return vectorStore.similaritySearch(aiRequest).stream().map(document -> {
			var metadata = document.getMetadata();
			return new SearchResult(document.getText(), UUID.fromString(metadata.get("documentId").toString()),
					metadata.get("filename").toString(), ((Number) metadata.get("chunkIndex")).intValue());
		}).toList();
	}
}
