package com.afaqy.poc.client.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientOptionsTests {

    @Test
    void usesDefaults() {
        ClientOptions options = ClientOptions.parse(new String[0]);

        assertEquals("127.0.0.1", options.host());
        assertEquals(9090, options.port());
        assertNull(options.login());
    }

    @Test
    void parsesCustomValues() {
        ClientOptions options = ClientOptions.parse(new String[]{"--host", "localhost", "--port", "9191", "--login", "alice"});

        assertEquals("localhost", options.host());
        assertEquals(9191, options.port());
        assertEquals("alice", options.login());
    }
}
