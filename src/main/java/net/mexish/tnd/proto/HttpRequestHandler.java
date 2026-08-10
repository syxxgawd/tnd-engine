package net.mexish.tnd.proto;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.mexish.tnd.MexicanWebServer;
import net.mexish.tnd.context.RequestProcessingContext;
import net.mexish.tnd.exception.RouteMissingException;
import net.mexish.tnd.exception.UnauthorizedException;

import java.io.IOException;

/**
 * @author mexish
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class HttpRequestHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    MexicanWebServer core;

    @Override
    protected void channelRead0(final @NonNull ChannelHandlerContext ctx,
                                final @NonNull FullHttpRequest req) {
        if (HttpUtil.is100ContinueExpected(req)) {
            ctx.writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.CONTINUE));
        }

        val procCtx = new RequestProcessingContext(req, ctx, core);

        try {
            core.execute(procCtx);
        } catch (final RouteMissingException ex) {
            procCtx.terminate(HttpResponseStatus.NOT_FOUND, "not found - tnd");
        } catch (final UnauthorizedException ex) {
            if (core.getConfig().suppressUnauthorized()) {
                procCtx.terminate(HttpResponseStatus.NOT_FOUND, "not found - tnd");
                return;
            }

            procCtx.terminate(HttpResponseStatus.UNAUTHORIZED, "unauthorized - tnd");
        } catch (final Throwable t) {
            procCtx.terminate(HttpResponseStatus.INTERNAL_SERVER_ERROR, "internal server err - tnd");
            throw new RuntimeException(t);
        }
    }

    @Override
    public void exceptionCaught(final @NonNull ChannelHandlerContext ctx,
                                final @NonNull Throwable cause) {
        if (cause instanceof IOException) {
            ctx.close();
        }
    }

}
