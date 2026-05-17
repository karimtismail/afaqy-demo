package com.afaqy.poc.webfluxserver.service;

import com.afaqy.poc.webfluxserver.ws.WebSocketChatConnection;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebSocketChatServiceTests {

    @Test
    void supportsWelcomeLoginBroadcastAndDisconnectThroughReactiveConnections() {
        WebSocketChatService chatService = new WebSocketChatService();
        TestConnection alice = newConnection("alice-session");
        TestConnection bob = newConnection("bob-session");

        WebSocketChatConnection aliceConnection = chatService.connect(alice.sessionId(), alice.outbound(), alice.open()::get);
        WebSocketChatConnection bobConnection = chatService.connect(bob.sessionId(), bob.outbound(), bob.open()::get);

        assertEquals(List.of(
                "[system] Welcome to the Spring chat demo.",
                "[system] Commands: /login <name>, /users, /pm <name> <message>, /ping, /help",
                "[system] Any other line is broadcast to every connected user."
        ), alice.messages());

        assertEquals(List.of(
                "[system] Welcome to the Spring chat demo.",
                "[system] Commands: /login <name>, /users, /pm <name> <message>, /ping, /help",
                "[system] Any other line is broadcast to every connected user."
        ), bob.messages());

        alice.clear();
        bob.clear();

        chatService.handleLine(aliceConnection, "/login alice");
        chatService.handleLine(bobConnection, "/login bob");
        chatService.handleLine(aliceConnection, "hello webflux");
        chatService.handleLine(bobConnection, "/ping");

        assertEquals(List.of(
                "[system] You are logged in as alice",
                "[system] bob joined the chat",
                "[alice] hello webflux"
        ), alice.messages());

        assertEquals(List.of(
                "[system] You are logged in as bob",
                "[alice] hello webflux",
                "[pong]"
        ), bob.messages());

        bob.open().set(false);
        chatService.disconnect(bobConnection);

        assertEquals("[system] bob left the chat", last(alice.messages()));
    }

    private static TestConnection newConnection(String sessionId) {
        Sinks.Many<String> outbound = Sinks.many().replay().all();
        List<String> messages = new CopyOnWriteArrayList<>();
        outbound.asFlux().subscribe(messages::add);
        return new TestConnection(sessionId, outbound, messages, new AtomicBoolean(true));
    }

    private static String last(List<String> messages) {
        return messages.get(messages.size() - 1);
    }

    private record TestConnection(
            String sessionId,
            Sinks.Many<String> outbound,
            List<String> messages,
            AtomicBoolean open
    ) {
        private void clear() {
            messages.clear();
        }
    }
}
