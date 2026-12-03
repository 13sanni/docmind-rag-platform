package com.docmind.backend.dto;

import java.time.Instant;

public record ConversationResponse(String id, String title, Instant createdAt, Instant updatedAt) { }
