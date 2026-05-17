package com.afaqy.poc.protocol.factory;

import com.afaqy.poc.protocol.model.ChatMessage;
import com.afaqy.poc.protocol.model.MessageType;

import java.time.Instant;

public final class ChatMessages {

    private ChatMessages() {
    }

    public static ChatMessage login(String username) {
        return new ChatMessage(MessageType.LOGIN, username, null, null, Instant.now());
    }

    public static ChatMessage chat(String from, String content) {
        return new ChatMessage(MessageType.CHAT, from, null, content, Instant.now());
    }

    public static ChatMessage privateMessage(String from, String to, String content) {
        return new ChatMessage(MessageType.PRIVATE, from, to, content, Instant.now());
    }

    public static ChatMessage system(String content) {
        return ChatMessage.system(content);
    }

    public static ChatMessage error(String content) {
        return ChatMessage.error(content);
    }

    public static ChatMessage pong() {
        return new ChatMessage(MessageType.PONG, "system", null, null, Instant.now());
    }
}
