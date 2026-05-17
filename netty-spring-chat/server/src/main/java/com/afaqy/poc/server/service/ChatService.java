package com.afaqy.poc.server.service;

import com.afaqy.poc.chatcore.service.ChatEngine;
import com.afaqy.poc.chatcore.session.InMemoryChatSessionRegistry;
import com.afaqy.poc.server.netty.NettyChatConnection;
import io.netty.channel.Channel;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    private final ChatEngine chatEngine = new ChatEngine(new InMemoryChatSessionRegistry());
    private final ConcurrentHashMap<Channel, NettyChatConnection> connections = new ConcurrentHashMap<>();

    public void onConnected(Channel channel) {
        chatEngine.onConnected(connection(channel));
    }

    public void onLine(Channel channel, String input) {
        chatEngine.onInput(connection(channel), input);
    }

    public void onDisconnected(Channel channel) {
        NettyChatConnection connection = connections.remove(channel);
        if (connection != null) {
            chatEngine.onDisconnected(connection);
        }
    }

    private NettyChatConnection connection(Channel channel) {
        return connections.computeIfAbsent(channel, NettyChatConnection::new);
    }
}
