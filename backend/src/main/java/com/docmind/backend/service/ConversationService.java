package com.docmind.backend.service;

import com.docmind.backend.dto.ConversationResponse;
import com.docmind.backend.dto.MessageResponse;
import com.docmind.backend.entity.Conversation;
import com.docmind.backend.entity.ChatMessage;
import com.docmind.backend.entity.MessageType;
import com.docmind.backend.entity.User;
import com.docmind.backend.repository.ChatMessageRepository;
import com.docmind.backend.repository.ConversationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ConversationService {
	private final ConversationRepository conversations;
	private final ChatMessageRepository messages;
	public ConversationService(ConversationRepository conversations, ChatMessageRepository messages) {
		this.conversations = conversations; this.messages = messages;
	}
	@Transactional(readOnly = true)
	public List<ConversationResponse> list(User user) {
		return conversations.findByUser_IdOrderByUpdatedAtDesc(user.getId()).stream().map(this::dto).toList();
	}
	@Transactional(readOnly = true)
	public List<MessageResponse> messages(String id, User user) {
		owned(id, user);
		return messages.findByConversation_IdOrderByCreatedAtAsc(id).stream()
				.map(m -> new MessageResponse(m.getId(), m.getMessageType(), m.getContent(), m.getCreatedAt())).toList();
	}
	@Transactional
	public void delete(String id, User user) { conversations.delete(owned(id, user)); }
	@Transactional
	public Conversation create(User user, String title) {
		return conversations.save(new Conversation(user, title));
	}
	@Transactional
	public void append(String id, User user, MessageType type, String content) {
		Conversation conversation = owned(id, user);
		messages.save(new ChatMessage(conversation, type, content));
		conversation.touch();
	}
	@Transactional
	public Conversation owned(String id, User user) {
		return conversations.findByIdAndUser_Id(id, user.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
	}
	private ConversationResponse dto(Conversation c) { return new ConversationResponse(c.getId(), c.getTitle(), c.getCreatedAt(), c.getUpdatedAt()); }
}
