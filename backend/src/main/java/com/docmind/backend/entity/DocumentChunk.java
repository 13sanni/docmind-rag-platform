package com.docmind.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "document_chunks", uniqueConstraints = @UniqueConstraint(name = "uk_document_chunk_index", columnNames = {"document_id", "chunk_index"}))
public class DocumentChunk {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "document_id", nullable = false)
	private DocumentMetadata document;
	@Column(name = "chunk_index", nullable = false)
	private int chunkIndex;
	@Column(columnDefinition = "TEXT", nullable = false)
	private String content;
	protected DocumentChunk() { }
	public DocumentChunk(DocumentMetadata document, int chunkIndex, String content) {
		this.document = document; this.chunkIndex = chunkIndex; this.content = content;
	}
	public Long getId() { return id; }
	public DocumentMetadata getDocument() { return document; }
	public int getChunkIndex() { return chunkIndex; }
	public String getContent() { return content; }
}
