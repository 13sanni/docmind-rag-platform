package com.docmind.backend.controller;

import com.docmind.backend.dto.DocumentResponse;
import com.docmind.backend.entity.User;
import com.docmind.backend.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {
	private final DocumentService documents;
	public DocumentController(DocumentService documents) { this.documents = documents; }

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	public DocumentResponse upload(@RequestParam("file") MultipartFile file, Authentication auth) {
		return documents.upload(file, (User) auth.getPrincipal());
	}
	@GetMapping
	public List<DocumentResponse> list(Authentication auth) { return documents.list((User) auth.getPrincipal()); }
	@GetMapping("/{id}")
	public DocumentResponse get(@PathVariable UUID id, Authentication auth) { return documents.get(id, (User) auth.getPrincipal()); }
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id, Authentication auth) { documents.delete(id, (User) auth.getPrincipal()); }
}
