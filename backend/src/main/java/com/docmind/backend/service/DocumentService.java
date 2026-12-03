package com.docmind.backend.service;

import com.docmind.backend.dto.DocumentResponse;
import com.docmind.backend.entity.DocumentMetadata;
import com.docmind.backend.entity.DocumentStatus;
import com.docmind.backend.entity.User;
import com.docmind.backend.repository.DocumentMetadataRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ai.vectorstore.VectorStore;
import com.docmind.backend.repository.DocumentChunkRepository;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {
	private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "txt", "md", "csv");
	private final DocumentMetadataRepository documents;
	private final DocumentStorageService storage;
	private final DocumentProcessingService processing;
	private final DocumentChunkRepository chunks;
	private final VectorStore vectorStore;
	private final long maxBytes;

	public DocumentService(DocumentMetadataRepository documents, DocumentStorageService storage, DocumentProcessingService processing,
			DocumentChunkRepository chunks, VectorStore vectorStore,
			@Value("${app.document-max-size:26214400}") long maxBytes) {
		this.documents = documents; this.storage = storage; this.processing = processing; this.chunks = chunks; this.vectorStore = vectorStore; this.maxBytes = maxBytes;
	}

	public DocumentResponse upload(MultipartFile file, User owner) {
		if (file == null || file.isEmpty() || file.getOriginalFilename() == null)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A non-empty file is required");
		if (file.getSize() > maxBytes) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File exceeds the upload limit");
		String filename = java.nio.file.Path.of(file.getOriginalFilename()).getFileName().toString().strip();
		int dot = filename.lastIndexOf('.');
		String extension = dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
		if (filename.isBlank() || !ALLOWED_EXTENSIONS.contains(extension))
			throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Unsupported document type");
		String key = storage.newKey();
		DocumentMetadata saved;
		try {
			storage.store(key, file);
			var document = new DocumentMetadata(filename, safeContentType(file.getContentType()), file.getSize(), owner, key);
			saved = documents.saveAndFlush(document);
		} catch (IOException | RuntimeException ex) {
			try { storage.delete(key); } catch (IOException ignored) { }
			throw ex instanceof RuntimeException runtime ? runtime : new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to store document");
		}
		processing.process(saved.getId());
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public List<DocumentResponse> list(User owner) { return documents.findByUser_IdOrderByCreatedAtDesc(owner.getId()).stream().map(this::toResponse).toList(); }

	@Transactional(readOnly = true)
	public DocumentResponse get(UUID id, User owner) { return toResponse(findOwned(id, owner)); }

	@Transactional
	public void delete(UUID id, User owner) {
		var document = findOwned(id, owner);
		var chunkIds = chunks.findByDocument_IdOrderByChunkIndexAsc(id).stream()
				.map(chunk -> id + ":" + chunk.getChunkIndex()).toList();
		chunks.deleteByDocument_Id(id);
		documents.delete(document);
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override public void afterCommit() {
				try {
					if (!chunkIds.isEmpty()) vectorStore.delete(chunkIds);
					storage.delete(document.getStorageKey());
				} catch (Exception ex) {
					log.error("Cleanup failed after deleting document {}", id, ex);
				}
			}
		});
	}

	private DocumentMetadata findOwned(UUID id, User owner) {
		return documents.findByIdAndUser_Id(id, owner.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
	}
	private DocumentResponse toResponse(DocumentMetadata d) {
		return new DocumentResponse(d.getId(), d.getFilename(), d.getContentType(), d.getFileSize(), d.getStatus(), d.getTotalPages(), d.getTotalChunks(), d.getCreatedAt(), d.getUpdatedAt());
	}
	private String safeContentType(String value) { return value == null ? "application/octet-stream" : value.substring(0, Math.min(value.length(), 150)); }
}
