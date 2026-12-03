package com.docmind.backend.controller;

import com.docmind.backend.dto.ChatRequest;
import com.docmind.backend.dto.ChatResponse;
import com.docmind.backend.entity.User;
import com.docmind.backend.service.RagService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {
	private final RagService rag;
	public ChatController(RagService rag) { this.rag = rag; }
	@PostMapping("/ask")
	public ChatResponse ask(@Valid @RequestBody ChatRequest request, Authentication authentication) {
		return rag.answer(request, (User) authentication.getPrincipal());
	}
}
