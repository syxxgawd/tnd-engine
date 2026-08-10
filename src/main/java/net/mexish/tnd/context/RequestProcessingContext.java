package net.mexish.tnd.context;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.DefaultFileRegion;
import io.netty.handler.codec.http.*;
import io.netty.handler.stream.ChunkedFile;
import io.netty.util.CharsetUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;
import net.mexish.tnd.MexicanWebServer;
import net.mexish.tnd.exception.UnauthorizedException;
import org.jetbrains.annotations.Nullable;

import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * simple context impl with chunked & zero-copy encoding for files
 * @author mexish
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class RequestProcessingContext {

    FullHttpRequest req;
    ChannelHandlerContext nettyCtx;

    MexicanWebServer core;

    AtomicBoolean responded = new AtomicBoolean(false);

    public void respond(final @NonNull FullHttpResponse raw) {
        if (!responded.compareAndSet(false, true)) {
            return;
        }

        writeAndFlush(raw);
    }

    public void respond(final @NonNull String str) {
        val res = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.OK,
                Unpooled.copiedBuffer(str, CharsetUtil.UTF_8)
        );

        res.headers().set(HttpHeaderNames.CONTENT_TYPE, HttpHeaderValues.TEXT_PLAIN + "; charset=UTF_8");
        HttpUtil.setContentLength(res, res.content().readableBytes());

        respond(res);
    }

    public void write(final @NonNull Object o) {
        if (deadChannel()) {
            return;
        }

        nettyCtx.channel().write(o);
    }

    public @Nullable ChannelFuture writeAndFlush(final @NonNull Object o) {
        if (deadChannel()) {
            return null;
        }

        return nettyCtx.channel().writeAndFlush(o);
    }

    public void respondWithFile(final @NonNull Path path, final @NonNull Object type) {
        if (!responded.compareAndSet(false, true)) {
            return;
        }

        try {
            val raf = new RandomAccessFile(path.toFile(), "r");
            val len = raf.length();
            val res = new DefaultHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK);
            val useZeroCopy = len > core.getConfig().zeroCopyThreshold();
            val keepAlive = HttpUtil.isKeepAlive(req);

            res.headers().set(HttpHeaderNames.CONTENT_TYPE, type);
            HttpUtil.setKeepAlive(res, keepAlive);

            if (useZeroCopy) {
                res.headers().set(HttpHeaderNames.CONTENT_LENGTH, len);
                write(res);

                val future = writeAndFlush(new DefaultFileRegion(raf.getChannel(), 0, len));

                if (future == null) {
                    raf.close();
                    nettyCtx.close();
                    return;
                }

                future.addListener(_ -> {
                    raf.close();
                    nettyCtx.close();
                });

                return;
            } // else do chunked

            HttpUtil.setTransferEncodingChunked(res, true);
            write(res);
            writeAndFlush(new HttpChunkedInput(new ChunkedFile(raf, 0, len, 8192)));
            writeLastCloseRaf(raf);
        } catch (final Throwable t) {
            throw new RuntimeException("failed while attempting to respond with file of type: " + type, t);
        }
    }

    public void respondWithFile(final @NonNull Path path) {
        respondWithFile(path, HttpHeaderValues.APPLICATION_OCTET_STREAM);
    }

    public void respondWithHtml(final @NonNull Path path) {
        if (Files.notExists(path) || !Files.isRegularFile(path)) {
            terminate(HttpResponseStatus.NOT_FOUND, "registered html doesnt exist // server-side error");
            return;
        }

        respondWithFile(path, HttpHeaderValues.TEXT_HTML);
    }

    public void respondWithStyle(final @NonNull Path path) {
        respondWithFile(path, HttpHeaderValues.TEXT_CSS);
    }

    public void terminate(final HttpResponseStatus code, final @NonNull String reason) {
        if (!responded.compareAndSet(false, true)) {
            return;
        }

        val res = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, code, Unpooled.copiedBuffer(reason, CharsetUtil.UTF_8));
        res.headers().set(HttpHeaderNames.CONTENT_TYPE, HttpHeaderValues.TEXT_PLAIN + "; charset=UTF-8");
        val future = writeAndFlush(res);

        if (future == null) {
            return;
        }

        future.addListener(ChannelFutureListener.CLOSE);
    }

    public void throwUnauthorized() {
        throw new UnauthorizedException();
    }

    public String header(final @NonNull String name) {
        return req.headers().get(name);
    }

    public FullHttpRequest raw() {
        return req;
    }

    private boolean deadChannel() {
        return !nettyCtx.channel().isActive();
    }

    @SneakyThrows
    private void writeLastCloseRaf(final @NonNull RandomAccessFile raf) {
        val future = writeAndFlush(LastHttpContent.EMPTY_LAST_CONTENT);

        if (future == null) {
            raf.close();
            return;
        }

        future.addListener(_ -> raf.close());
    }

    public boolean hasResponded() {
        return responded.get();
    }

}
