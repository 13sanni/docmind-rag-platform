package com.docmind.backend.service;

import com.docmind.backend.entity.DocumentStatus;
import com.docmind.backend.processing.DocumentParser;
import com.docmind.backend.processing.TextChunker;
import com.docmind.backend.repository.DocumentMetadataRepository;
import com.docmind.backend.repository.DocumentChunkRepository;
import com.docmind.backend.entity.DocumentChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentProcessingService {
	private static final Logger log = LoggerFactory.getLogger(DocumentProcessingService.class);
	private final DocumentMetadataRepository documents;
	private final DocumentStorageService storage;
	private final DocumentParser parser;
	private final TextChunker chunker;
	private final DocumentChunkRepository chunks;
	private final VectorStore vectorStore;

	public DocumentProcessingService(DocumentMetadataRepository documents, DocumentStorageService storage,
			DocumentParser parser, TextChunker chunker, DocumentChunkRepository chunks, VectorStore vectorStore) {
		this.documents = documents; this.storage = storage; this.parser = parser; this.chunker = chunker; this.chunks = chunks; this.vectorStore = vectorStore;
	}

	@Transactional(noRollbackFor = DocumentProcessingException.class)
	public List<String> process(UUID id) {
		var document = documents.findById(id).orElseThrow();
		document.setStatus(DocumentStatus.PROCESSING);
		document.setErrorMessage(null);
		try (var input = storage.open(document.getStorageKey())) {
			String text = parser.extract(input, document.getFilename());
			List<String> chunks = chunker.split(text);
			if (chunks.isEmpty()) throw new IllegalArgumentException("Document contains no extractable text");
			this.chunks.deleteByDocument_Id(id);
			this.chunks.saveAll(java.util.stream.IntStream.range(0, chunks.size())
					.mapToObj(index -> new DocumentChunk(document, index, chunks.get(index))).toList());
			var vectorDocuments = java.util.stream.IntStream.range(0, chunks.size()).mapToObj(index ->
				new Document(id + ":" + index, chunks.get(index), java.util.Map.of(
						"documentId", id.toString(), "userId", document.getUser().getId(),
						"filename", document.getFilename(), "chunkIndex", index)))
				.toList();
			vectorStore.add(vectorDocuments);
			document.setTotalPages(1);
			document.setTotalChunks(chunks.size());
			document.setStatus(DocumentStatus.INDEXED);
			return chunks;
		} catch (Exception ex) {
			try {
				var persistedChunkIds = this.chunks.findByDocument_IdOrderByChunkIndexAsc(id).stream()
						.map(chunk -> id + ":" + chunk.getChunkIndex()).toList();
				if (!persistedChunkIds.isEmpty()) vectorStore.delete(persistedChunkIds);
			} catch (Exception cleanupError) {
				log.error("Vector cleanup failed for document {}", id, cleanupError);
			}
			this.chunks.deleteByDocument_Id(id);
			document.setStatus(DocumentStatus.FAILED);
			document.setErrorMessage("Document processing failed");
			log.warn("Document processing failed for id {}: {}", id, ex.toString());
			throw new DocumentProcessingException("Unable to process document", ex);
		}
	}
}
