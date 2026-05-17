package com.afaqy.poc.protocol.format;

import com.afaqy.poc.protocol.model.ChatMessage;

public final class ChatMessageFormatter {

    private ChatMessageFormatter() {
    }

    public static String format(ChatMessage message) {
        return switch (message.type()) {
            case LOGIN -> "[system] " + message.from() + " joined the chat";
            case CHAT -> "[" + message.from() + "] " + message.content();
            case PRIVATE -> "[private " + message.from() + " -> " + message.to() + "] " + message.content();
            case SYSTEM -> "[system] " + message.content();
            case PING -> "[ping] " + message.from();
            case PONG -> "[pong]";
            case ERROR -> "[error] " + message.content();
        };
    }

    public static String formatLine(ChatMessage message) {
        return format(message) + "\n";
    }
}
