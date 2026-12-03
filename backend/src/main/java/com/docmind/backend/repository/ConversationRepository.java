package com.docmind.backend.repository;

import com.docmind.backend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, String> {
	List<Conversation> findByUser_IdOrderByUpdatedAtDesc(Long userId);
	Optional<Conversation> findByIdAndUser_Id(String id, Long userId);
	long deleteByIdAndUser_Id(String id, Long userId);
}
