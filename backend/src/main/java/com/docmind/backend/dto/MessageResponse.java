package com.docmind.backend.dto;

import com.docmind.backend.entity.MessageType;
import java.time.Instant;

public record MessageResponse(Long id, MessageType type, String content, Instant createdAt) { }
