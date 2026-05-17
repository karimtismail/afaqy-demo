package com.poc.blackbox.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Component
public class LiveBroadcaster {

    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    public void register(WebSocketSession session) {
        sessions.add(session);
        log.info("WS connected; sessions={}", sessions.size());
    }

    public void unregister(WebSocketSession session) {
        sessions.remove(session);
        log.info("WS disconnected; sessions={}", sessions.size());
    }

    public void broadcast(String json) {
        TextMessage msg = new TextMessage(json);
        for (WebSocketSession s : sessions) {
            if (!s.isOpen()) {
                sessions.remove(s);
                continue;
            }
            try {
                synchronized (s) {
                    s.sendMessage(msg);
                }
            } catch (IOException e) {
                log.warn("WS send failed for {}: {}", s.getId(), e.getMessage());
                sessions.remove(s);
            }
        }
    }
}
