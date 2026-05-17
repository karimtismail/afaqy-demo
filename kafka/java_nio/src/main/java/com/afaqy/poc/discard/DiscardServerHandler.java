package com.afaqy.poc.discard;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.CharsetUtil;

public class DiscardServerHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {

        ByteBuf in = (ByteBuf) msg;

        try {
////            while (in.isReadable()) {
////                System.out.print((char) in.readByte());
////            }
            String received =
                    in.toString(CharsetUtil.US_ASCII);

            System.out.println("Received: " + received);

            ctx.writeAndFlush(received);

        } finally {
            in.release();
        }
    }


    @Override
    public void exceptionCaught(
            ChannelHandlerContext ctx,
            Throwable cause
    ) {
        cause.printStackTrace();
        ctx.close();
    }
}