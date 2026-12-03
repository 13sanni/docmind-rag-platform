package com.docmind.backend.controller;

import com.docmind.backend.dto.ConversationResponse;
import com.docmind.backend.dto.MessageResponse;
import com.docmind.backend.entity.User;
import com.docmind.backend.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
	private final ConversationService conversations;
	public ConversationController(ConversationService conversations) { this.conversations = conversations; }
	@GetMapping
	public List<ConversationResponse> list(Authentication auth) { return conversations.list((User) auth.getPrincipal()); }
	@GetMapping("/{id}/messages")
	public List<MessageResponse> messages(@PathVariable String id, Authentication auth) {
		return conversations.messages(id, (User) auth.getPrincipal());
	}
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String id, Authentication auth) { conversations.delete(id, (User) auth.getPrincipal()); }
}
