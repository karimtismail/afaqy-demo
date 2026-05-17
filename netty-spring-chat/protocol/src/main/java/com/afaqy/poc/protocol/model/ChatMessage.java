package com.afaqy.poc.protocol.model;

import java.time.Instant;

public record ChatMessage(
        MessageType type,
        String from,
        String to,
        String content,
        Instant timestamp
) {
    public static ChatMessage system(String content) {
        return new ChatMessage(MessageType.SYSTEM, "system", null, content, Instant.now());
    }

    public static ChatMessage error(String content) {
        return new ChatMessage(MessageType.ERROR, "system", null, content, Instant.now());
    }
}
