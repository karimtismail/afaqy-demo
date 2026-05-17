package com.afaqy.poc.chatcore.session;

import com.afaqy.poc.protocol.model.ChatMessage;

public interface ChatConnection {

    String connectionId();

    boolean isOpen();

    void send(ChatMessage message);
}
