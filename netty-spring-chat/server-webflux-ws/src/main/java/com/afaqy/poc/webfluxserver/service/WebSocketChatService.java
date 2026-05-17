package com.afaqy.poc.webfluxserver.service;

import com.afaqy.poc.chatcore.service.ChatEngine;
import com.afaqy.poc.chatcore.session.InMemoryChatSessionRegistry;
import com.afaqy.poc.webfluxserver.ws.WebSocketChatConnection;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Sinks;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

@Service
public class WebSocketChatService {

    private final ChatEngine chatEngine = new ChatEngine(new InMemoryChatSessionRegistry());
    private final ConcurrentHashMap<String, WebSocketChatConnection> connections = new ConcurrentHashMap<>();

    public WebSocketChatConnection connect(String sessionId, Sinks.Many<String> outbound, BooleanSupplier openSupplier) {
        WebSocketChatConnection connection = new WebSocketChatConnection(sessionId, outbound, openSupplier);
        connections.put(sessionId, connection);
        chatEngine.onConnected(connection);
        return connection;
    }

    public void handleLine(WebSocketChatConnection connection, String input) {
        chatEngine.onInput(connection, input);
    }

    public void disconnect(WebSocketChatConnection connection) {
        connections.remove(connection.connectionId());
        chatEngine.onDisconnected(connection);
    }
}
