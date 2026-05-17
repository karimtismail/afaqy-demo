package com.afaqy.poc.webfluxserver.ws;

import com.afaqy.poc.chatcore.session.ChatConnection;
import com.afaqy.poc.protocol.format.ChatMessageFormatter;
import com.afaqy.poc.protocol.model.ChatMessage;
import reactor.core.publisher.Sinks;

import java.util.function.BooleanSupplier;

public class WebSocketChatConnection implements ChatConnection {

    private final String sessionId;
    private final Sinks.Many<String> outbound;
    private final BooleanSupplier openSupplier;

    public WebSocketChatConnection(String sessionId, Sinks.Many<String> outbound, BooleanSupplier openSupplier) {
        this.sessionId = sessionId;
        this.outbound = outbound;
        this.openSupplier = openSupplier;
    }

    @Override
    public String connectionId() {
        return sessionId;
    }

    @Override
    public boolean isOpen() {
        return openSupplier.getAsBoolean();
    }

    @Override
    public void send(ChatMessage message) {
        outbound.emitNext(ChatMessageFormatter.format(message), Sinks.EmitFailureHandler.FAIL_FAST);
    }

    public void complete() {
        outbound.emitComplete(Sinks.EmitFailureHandler.FAIL_FAST);
    }
}
