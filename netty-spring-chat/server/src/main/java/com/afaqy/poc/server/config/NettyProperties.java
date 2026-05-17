package com.afaqy.poc.server.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "netty")
public class NettyProperties {

    private int port = 9090;
    private int maxFrameLength = 4096;
}
