package com.example.aichatbackend.dto;

import java.time.Instant;

import com.example.aichatbackend.entity.ChatMessage;
import com.example.aichatbackend.entity.User;

public record ChatMessageResponse(
Long id,
User user,
String role,
String content,
Instant createdAt
) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
            message.getId(),
            message.getUser(),
            message.getRole(),
            message.getContent(),
            message.getCreatedAt()
        );
    }
}
