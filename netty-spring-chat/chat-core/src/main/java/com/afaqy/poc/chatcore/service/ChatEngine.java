package com.afaqy.poc.chatcore.service;

import com.afaqy.poc.chatcore.session.ChatConnection;
import com.afaqy.poc.chatcore.session.InMemoryChatSessionRegistry;
import com.afaqy.poc.protocol.factory.ChatMessages;
import com.afaqy.poc.protocol.model.ChatMessage;

import java.util.List;

public class ChatEngine {

    private final InMemoryChatSessionRegistry sessions;

    public ChatEngine(InMemoryChatSessionRegistry sessions) {
        this.sessions = sessions;
    }

    public void onConnected(ChatConnection connection) {
        send(connection, ChatMessages.system("Welcome to the Spring chat demo."));
        send(connection, ChatMessages.system("Commands: /login <name>, /users, /pm <name> <message>, /ping, /help"));
        send(connection, ChatMessages.system("Any other line is broadcast to every connected user."));
    }

    public void onInput(ChatConnection connection, String input) {
        if (input.equals("/help")) {
            onConnected(connection);
            return;
        }

        if (input.equals("/users")) {
            showUsers(connection);
            return;
        }

        if (input.equals("/ping")) {
            send(connection, ChatMessages.pong());
            return;
        }

        if (input.startsWith("/login ")) {
            login(connection, input.substring("/login ".length()).trim());
            return;
        }

        if (input.startsWith("/pm ")) {
            sendPrivateMessage(connection, input.substring("/pm ".length()).trim());
            return;
        }

        broadcastPublicMessage(connection, input);
    }

    public void onDisconnected(ChatConnection connection) {
        String username = sessions.unregister(connection);

        if (username != null) {
            broadcast(ChatMessages.system(username + " left the chat"));
        }
    }

    private void login(ChatConnection connection, String username) {
        if (username.isBlank()) {
            send(connection, ChatMessages.error("Username is required. Example: /login alice"));
            return;
        }

        if (!username.matches("[A-Za-z0-9_-]+")) {
            send(connection, ChatMessages.error("Use only letters, digits, '-' or '_' in usernames."));
            return;
        }

        if (!sessions.register(username, connection)) {
            send(connection, ChatMessages.error("Username '" + username + "' is already in use."));
            return;
        }

        send(connection, ChatMessages.system("You are logged in as " + username));
        broadcastExcept(connection, ChatMessages.login(username));
    }

    private void showUsers(ChatConnection connection) {
        List<String> usernames = sessions.usernames();

        if (usernames.isEmpty()) {
            send(connection, ChatMessages.system("No users are connected yet."));
            return;
        }

        send(connection, ChatMessages.system("Connected users: " + String.join(", ", usernames)));
    }

    private void sendPrivateMessage(ChatConnection sender, String payload) {
        String from = requireUsername(sender);

        if (from == null) {
            return;
        }

        String[] parts = payload.split("\\s+", 2);
        if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
            send(sender, ChatMessages.error("Usage: /pm <username> <message>"));
            return;
        }

        ChatConnection target = sessions.findByUsername(parts[0]);
        if (target == null) {
            send(sender, ChatMessages.error("User '" + parts[0] + "' is not connected."));
            return;
        }

        ChatMessage privateMessage = ChatMessages.privateMessage(from, parts[0], parts[1]);
        send(target, privateMessage);

        if (!target.connectionId().equals(sender.connectionId())) {
            send(sender, privateMessage);
        }
    }

    private void broadcastPublicMessage(ChatConnection sender, String message) {
        String username = requireUsername(sender);

        if (username == null) {
            return;
        }

        broadcast(ChatMessages.chat(username, message));
    }

    private String requireUsername(ChatConnection connection) {
        String username = sessions.username(connection);

        if (username == null) {
            send(connection, ChatMessages.error("Login first with /login <name>."));
        }

        return username;
    }

    private void broadcast(ChatMessage message) {
        for (ChatConnection connection : sessions.allConnections()) {
            if (connection.isOpen()) {
                send(connection, message);
            }
        }
    }

    private void broadcastExcept(ChatConnection excluded, ChatMessage message) {
        for (ChatConnection connection : sessions.allConnections()) {
            if (!connection.connectionId().equals(excluded.connectionId()) && connection.isOpen()) {
                send(connection, message);
            }
        }
    }

    private void send(ChatConnection connection, ChatMessage message) {
        connection.send(message);
    }
}
