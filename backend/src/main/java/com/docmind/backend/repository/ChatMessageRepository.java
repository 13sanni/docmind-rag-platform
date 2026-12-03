package com.docmind.backend.repository;

import com.docmind.backend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
	List<ChatMessage> findByConversation_IdOrderByCreatedAtAsc(String conversationId);
	List<ChatMessage> findTopNByConversation_IdOrderByCreatedAtDesc(String conversationId, int limit);
	long deleteByConversation_Id(String conversationId);
}
