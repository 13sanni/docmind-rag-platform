package com.docmind.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_metadata")
public class DocumentMetadata {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 255)
	private String filename;

	@Column(nullable = false, length = 150)
	private String contentType;

	@Column(nullable = false)
	private long fileSize;

	private Integer totalPages;
	private Integer totalChunks;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private DocumentStatus status = DocumentStatus.UPLOADING;

	@Column(length = 1000)
	private String errorMessage;

	@Column(nullable = false, unique = true, length = 36)
	private String storageKey;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	protected DocumentMetadata() {
	}

	public DocumentMetadata(String filename, String contentType, long fileSize, User user, String storageKey) {
		this.filename = filename;
		this.contentType = contentType;
		this.fileSize = fileSize;
		this.user = user;
		this.storageKey = storageKey;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() { updatedAt = Instant.now(); }

	public UUID getId() { return id; }
	public String getFilename() { return filename; }
	public String getContentType() { return contentType; }
	public long getFileSize() { return fileSize; }
	public Integer getTotalPages() { return totalPages; }
	public Integer getTotalChunks() { return totalChunks; }
	public DocumentStatus getStatus() { return status; }
	public String getErrorMessage() { return errorMessage; }
	public Instant getCreatedAt() { return createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }
	public User getUser() { return user; }
	public String getStorageKey() { return storageKey; }
	public void setStatus(DocumentStatus status) { this.status = status; }
	public void setTotalPages(Integer totalPages) { this.totalPages = totalPages; }
	public void setTotalChunks(Integer totalChunks) { this.totalChunks = totalChunks; }
	public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
