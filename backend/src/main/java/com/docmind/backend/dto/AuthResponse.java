package com.docmind.backend.dto;

public record AuthResponse(String accessToken, UserResponse user) {
	public record UserResponse(Long id, String username, String email, String role) { }
}
