package com.afaqy.poc.chatcore.service;

import com.afaqy.poc.chatcore.session.ChatConnection;
import com.afaqy.poc.chatcore.session.InMemoryChatSessionRegistry;
import com.afaqy.poc.protocol.format.ChatMessageFormatter;
import com.afaqy.poc.protocol.model.ChatMessage;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatEngineTests {

    @Test
    void welcomesClientAndRequiresLoginBeforeBroadcast() {
        ChatEngine chatEngine = new ChatEngine(new InMemoryChatSessionRegistry());
        FakeConnection connection = new FakeConnection("alice-connection");

        chatEngine.onConnected(connection);

        assertEquals(List.of(
                "[system] Welcome to the Spring chat demo.",
                "[system] Commands: /login <name>, /users, /pm <name> <message>, /ping, /help",
                "[system] Any other line is broadcast to every connected user."
        ), connection.messages());

        chatEngine.onInput(connection, "hello everyone");

        assertEquals("[error] Login first with /login <name>.", last(connection.messages()));
    }

    @Test
    void supportsLoginBroadcastPrivateMessagesAndUserListing() {
        ChatEngine chatEngine = new ChatEngine(new InMemoryChatSessionRegistry());
        FakeConnection alice = new FakeConnection("alice-connection");
        FakeConnection bob = new FakeConnection("bob-connection");

        chatEngine.onConnected(alice);
        chatEngine.onConnected(bob);
        alice.clear();
        bob.clear();

        chatEngine.onInput(alice, "/login alice");
        assertEquals(List.of("[system] You are logged in as alice"), alice.messages());

        chatEngine.onInput(bob, "/login bob");
        assertEquals(List.of("[system] You are logged in as bob"), bob.messages());
        assertEquals("[system] bob joined the chat", last(alice.messages()));

        chatEngine.onInput(alice, "hello team");
        assertEquals("[alice] hello team", last(alice.messages()));
        assertEquals("[alice] hello team", last(bob.messages()));

        chatEngine.onInput(alice, "/pm bob secret");
        assertEquals("[private alice -> bob] secret", last(alice.messages()));
        assertEquals("[private alice -> bob] secret", last(bob.messages()));

        chatEngine.onInput(bob, "/users");
        assertEquals("[system] Connected users: alice, bob", last(bob.messages()));
    }

    private static String last(List<String> messages) {
        return messages.get(messages.size() - 1);
    }

    private static final class FakeConnection implements ChatConnection {

        private final String connectionId;
        private final List<String> messages = new ArrayList<>();

        private FakeConnection(String connectionId) {
            this.connectionId = connectionId;
        }

        @Override
        public String connectionId() {
            return connectionId;
        }

        @Override
        public boolean isOpen() {
            return true;
        }

        @Override
        public void send(ChatMessage message) {
            messages.add(ChatMessageFormatter.format(message));
        }

        private List<String> messages() {
            return messages;
        }

        private void clear() {
            messages.clear();
        }
    }
}
