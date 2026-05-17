package com.afaqy.poc.server.demo;

import com.afaqy.poc.server.config.NettyProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DemoUsageLogger {

    private final NettyProperties properties;

    @EventListener(ApplicationReadyEvent.class)
    public void logUsage() {
        log.info("Connect with: nc localhost {}", properties.getPort());
        log.info("Then run: /login alice");
        log.info("Commands: /users, /pm <name> <message>, /ping, /help");
    }
}
