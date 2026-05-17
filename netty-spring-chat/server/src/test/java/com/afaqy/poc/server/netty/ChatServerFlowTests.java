package com.afaqy.poc.server.netty;

import com.afaqy.poc.server.service.ChatService;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

class ChatServerFlowTests {

    @Test
    void welcomesClientAndRequiresLoginBeforeBroadcast() {
        ChatService chatService = new ChatService();
        EmbeddedChannel channel = new EmbeddedChannel();

        chatService.onConnected(channel);

        assertOutbound(channel, "[system] Welcome to the Spring chat demo.\n");
        assertOutbound(channel, "[system] Commands: /login <name>, /users, /pm <name> <message>, /ping, /help\n");
        assertOutbound(channel, "[system] Any other line is broadcast to every connected user.\n");

        chatService.onLine(channel, "hello everyone");

        assertOutbound(channel, "[error] Login first with /login <name>.\n");
    }

    @Test
    void supportsLoginPingAndUserListing() {
        ChatService chatService = new ChatService();
        EmbeddedChannel channel = new EmbeddedChannel();

        chatService.onConnected(channel);

        drainWelcome(channel);

        chatService.onLine(channel, "/login alice");
        assertOutbound(channel, "[system] You are logged in as alice\n");

        chatService.onLine(channel, "/ping");
        assertOutbound(channel, "[pong]\n");

        chatService.onLine(channel, "/users");
        assertOutbound(channel, "[system] Connected users: alice\n");

        chatService.onLine(channel, "hello team");
        assertOutbound(channel, "[alice] hello team\n");
    }

    private static void drainWelcome(EmbeddedChannel channel) {
        assertOutbound(channel, "[system] Welcome to the Spring chat demo.\n");
        assertOutbound(channel, "[system] Commands: /login <name>, /users, /pm <name> <message>, /ping, /help\n");
        assertOutbound(channel, "[system] Any other line is broadcast to every connected user.\n");
    }

    private static void assertOutbound(EmbeddedChannel channel, String expected) {
        Object outbound = channel.readOutbound();
        org.junit.jupiter.api.Assertions.assertEquals(expected, outbound);
    }

}
