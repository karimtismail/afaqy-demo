package com.afaqy.poc.time;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

public class TimeClient {

    public static void main(String[] args) {

        String host = "localhost";
        int port = 8080;

        EventLoopGroup workerGroup =
                new NioEventLoopGroup();

        try {

            Bootstrap bootstrap = new Bootstrap();

            bootstrap.group(workerGroup)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .handler(new ChannelInitializer<SocketChannel>() {

                        @Override
                        protected void initChannel(SocketChannel ch) {

                            ch.pipeline().addLast(
                                    new TimeClientHandler()
                            );
                        }
                    });

            ChannelFuture future =
                    bootstrap.connect(host, port).sync();

            future.channel()
                    .closeFuture()
                    .sync();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            workerGroup.shutdownGracefully();
        }
    }
}