package com.afaqy.poc.server.netty;

import com.afaqy.poc.server.service.ChatService;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ChatServerHandler extends SimpleChannelInboundHandler<String> {

    private final ChatService chatService;

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        chatService.onConnected(ctx.channel());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) {
        String input = msg.trim();

        if (input.isBlank()) {
            return;
        }
        chatService.onLine(ctx.channel(), input);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        chatService.onDisconnected(ctx.channel());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.warn("Closing client connection after pipeline error", cause);
        chatService.onDisconnected(ctx.channel());
        ctx.close();
    }
}
