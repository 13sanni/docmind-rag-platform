package com.docmind.backend.controller;

import com.docmind.backend.dto.SearchRequest;
import com.docmind.backend.dto.SearchResult;
import com.docmind.backend.entity.User;
import com.docmind.backend.service.SemanticSearchService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {
	private final SemanticSearchService search;
	public SearchController(SemanticSearchService search) { this.search = search; }

	@PostMapping
	public List<SearchResult> search(@Valid @RequestBody SearchRequest request, Authentication authentication) {
		return search.search(request, (User) authentication.getPrincipal());
	}
}
