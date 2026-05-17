package com.afaqy.poc.client;

import com.afaqy.poc.client.config.ClientOptions;
import com.afaqy.poc.client.netty.ClientChannelInitializer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class ClientCliApplication {

    private ClientCliApplication() {
    }

    public static void main(String[] args) throws Exception {
        ClientOptions options = ClientOptions.parse(args);
        EventLoopGroup group = new NioEventLoopGroup(1);

        try {
            Bootstrap bootstrap = new Bootstrap()
                    .group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ClientChannelInitializer());

            Channel channel = bootstrap.connect(options.host(), options.port()).sync().channel();

            System.out.printf("Connected to %s:%d%n", options.host(), options.port());
            System.out.println("Type /quit to exit.");

            if (options.login() != null) {
                channel.writeAndFlush("/login " + options.login() + "\n").sync();
            }

            try (BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                String line;
                while (channel.isActive() && (line = console.readLine()) != null) {
                    if ("/quit".equalsIgnoreCase(line.trim())) {
                        channel.close().syncUninterruptibly();
                        break;
                    }

                    channel.writeAndFlush(line + "\n").sync();
                }
            }
        } finally {
            group.shutdownGracefully().syncUninterruptibly();
        }
    }
}
