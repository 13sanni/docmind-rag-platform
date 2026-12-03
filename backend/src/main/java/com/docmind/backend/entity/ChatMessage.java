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
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "conversation_id", nullable = false)
	private Conversation conversation;

	@Enumerated(EnumType.STRING)
	@Column(name = "message_type", nullable = false, length = 20)
	private MessageType messageType;

	@Column(columnDefinition = "TEXT", nullable = false)
	private String content;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected ChatMessage() {
	}

	public ChatMessage(Conversation conversation, MessageType messageType, String content) {
		this.conversation = conversation;
		this.messageType = messageType;
		this.content = content;
	}

	@PrePersist
	void onCreate() { createdAt = Instant.now(); }

	public Long getId() { return id; }
	public Conversation getConversation() { return conversation; }
	public MessageType getMessageType() { return messageType; }
	public String getContent() { return content; }
	public Instant getCreatedAt() { return createdAt; }
}
