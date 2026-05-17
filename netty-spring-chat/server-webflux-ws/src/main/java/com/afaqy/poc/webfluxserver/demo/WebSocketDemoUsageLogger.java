package com.afaqy.poc.webfluxserver.demo;

import com.afaqy.poc.webfluxserver.config.WebSocketChatProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketDemoUsageLogger {

    private final WebSocketChatProperties properties;

    @Value("${server.port:8081}")
    private int port;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        log.info("WebFlux WebSocket chat server is ready at ws://localhost:{}{}", port, properties.getPath());
        log.info("Open the built-in demo page at http://localhost:{}/", port);
        log.info("If you use a browser console, use one opened on localhost. A random HTTPS page may block ws://localhost with CSP.");
    }
}
