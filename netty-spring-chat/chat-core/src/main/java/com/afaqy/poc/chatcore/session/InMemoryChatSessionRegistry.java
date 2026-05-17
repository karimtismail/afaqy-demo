package com.afaqy.poc.chatcore.session;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryChatSessionRegistry {

    private final ConcurrentHashMap<String, ChatConnection> users = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, String> connections = new ConcurrentHashMap<>();

    public synchronized boolean register(String username, ChatConnection connection) {
        ChatConnection existingConnection = users.get(username);
        if (existingConnection != null && !existingConnection.connectionId().equals(connection.connectionId())) {
            return false;
        }

        String previousUsername = connections.put(connection.connectionId(), username);
        if (previousUsername != null && !previousUsername.equals(username)) {
            users.remove(previousUsername);
        }

        users.put(username, connection);
        return true;
    }

    public String username(ChatConnection connection) {
        return connections.get(connection.connectionId());
    }

    public synchronized String unregister(ChatConnection connection) {
        String username = connections.remove(connection.connectionId());
        if (username != null) {
            users.remove(username, connection);
        }

        return username;
    }

    public ChatConnection findByUsername(String username) {
        return users.get(username);
    }

    public List<String> usernames() {
        List<String> usernames = new ArrayList<>(users.keySet());
        usernames.sort(String::compareTo);
        return usernames;
    }

    public Collection<ChatConnection> allConnections() {
        return List.copyOf(users.values());
    }
}
