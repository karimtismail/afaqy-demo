package com.afaqy.poc.webfluxserver.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "chat.websocket")
public class WebSocketChatProperties {

    private String path = "/chat";
}
