package com.afaqy.poc.server.netty;

import com.afaqy.poc.chatcore.session.ChatConnection;
import com.afaqy.poc.protocol.format.ChatMessageFormatter;
import com.afaqy.poc.protocol.model.ChatMessage;
import io.netty.channel.Channel;

public class NettyChatConnection implements ChatConnection {

    private final Channel channel;

    public NettyChatConnection(Channel channel) {
        this.channel = channel;
    }

    @Override
    public String connectionId() {
        return channel.id().asLongText();
    }

    @Override
    public boolean isOpen() {
        return channel.isOpen();
    }

    @Override
    public void send(ChatMessage message) {
        channel.writeAndFlush(ChatMessageFormatter.formatLine(message));
    }
}
