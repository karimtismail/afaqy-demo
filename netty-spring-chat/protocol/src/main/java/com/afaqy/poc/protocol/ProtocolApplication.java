package com.afaqy.poc.protocol;

import com.afaqy.poc.protocol.factory.ChatMessages;
import com.afaqy.poc.protocol.format.ChatMessageFormatter;

public final class ProtocolApplication {

    private ProtocolApplication() {
    }

    public static void main(String[] args) {
        System.out.println("Protocol module demo");
        System.out.println(ChatMessageFormatter.format(ChatMessages.system("Shared protocol types live here.")));
        System.out.println(ChatMessageFormatter.format(ChatMessages.login("alice")));
        System.out.println(ChatMessageFormatter.format(ChatMessages.chat("alice", "hello from the protocol module")));
        System.out.println(ChatMessageFormatter.format(ChatMessages.privateMessage("alice", "bob", "secret")));
        System.out.println(ChatMessageFormatter.format(ChatMessages.pong()));
    }
}
