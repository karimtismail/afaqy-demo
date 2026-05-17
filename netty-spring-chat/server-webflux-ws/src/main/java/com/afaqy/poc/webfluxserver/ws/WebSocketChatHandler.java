package com.afaqy.poc.webfluxserver.ws;

import com.afaqy.poc.webfluxserver.service.WebSocketChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketChatHandler implements WebSocketHandler {

    private final WebSocketChatService chatService;

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        Sinks.Many<String> outbound = Sinks.many().unicast().onBackpressureBuffer();
        WebSocketChatConnection connection = chatService.connect(session.getId(), outbound, session::isOpen);

        Mono<Void> receive = session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .doOnNext(line -> chatService.handleLine(connection, line))
                .doOnError(error -> log.warn("Closing WebSocket session {} after error", session.getId(), error))
                .doFinally(signalType -> {
                    chatService.disconnect(connection);
                    connection.complete();
                })
                .then();

        Mono<Void> send = session.send(outbound.asFlux().map(session::textMessage));

        return Mono.when(receive, send);
    }
}
