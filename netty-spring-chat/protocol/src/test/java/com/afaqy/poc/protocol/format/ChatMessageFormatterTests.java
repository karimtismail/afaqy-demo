package com.afaqy.poc.protocol.format;

import com.afaqy.poc.protocol.factory.ChatMessages;
import com.afaqy.poc.protocol.model.ChatMessage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatMessageFormatterTests {

    @Test
    void formatsBroadcastMessages() {
        ChatMessage message = ChatMessages.chat("alice", "hello");

        assertEquals("[alice] hello", ChatMessageFormatter.format(message));
    }

    @Test
    void formatsPrivateMessages() {
        ChatMessage message = ChatMessages.privateMessage("alice", "bob", "secret");

        assertEquals("[private alice -> bob] secret", ChatMessageFormatter.format(message));
    }

    @Test
    void formatsSystemAndErrorMessages() {
        assertEquals("[system] server ready", ChatMessageFormatter.format(ChatMessages.system("server ready")));
        assertEquals("[error] login required", ChatMessageFormatter.format(ChatMessages.error("login required")));
        assertEquals("[pong]", ChatMessageFormatter.format(ChatMessages.pong()));
    }
}
