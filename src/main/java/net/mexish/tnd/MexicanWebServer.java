package net.mexish.tnd;

import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.stream.ChunkedWriteHandler;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.mexish.libs.netbasic.channel.ServerConnection;
import net.mexish.libs.netbasic.transport.impl.TcpProfile;
import net.mexish.libs.netbasic.transport.impl.UdsProfile;
import net.mexish.tnd.config.WebServerConfiguration;
import net.mexish.tnd.route.PageManager;
import net.mexish.tnd.proto.HttpRequestHandler;
import net.mexish.tnd.route.Route;
import net.mexish.tnd.route.RouteGroup;
import org.jetbrains.annotations.NotNull;

/**
 * @author mexish
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Getter
public final class MexicanWebServer extends PageManager {

    WebServerConfiguration config;

    /**
     * bootstrap the server instance
     * @param blocking whether to block the current thread until the connection is closed or not
     */
    @SneakyThrows(InterruptedException.class)
    public void start(final boolean blocking) {
        setPageLocation(config.pageDir());

        val sockName = config.sockName();
        val profile = sockName == null ? new TcpProfile(0, config.host(), config.port()) : new UdsProfile(0, sockName);

        val connection = new ServerConnection(profile).protocolLayer(pipe -> {
            pipe.addLast(new HttpServerCodec());
            pipe.addLast(new HttpObjectAggregator(1048576));
            pipe.addLast(new ChunkedWriteHandler());
            pipe.addLast(new HttpRequestHandler(this));
        });

        val future = connection.bind();

        if (!blocking) {
            return;
        }

        future.channel().closeFuture().sync();
    }

    /**
     * bootstrap the server instance
     */
    public void start() {
        start(false);
    }

    public void multiGroup(final @NonNull RouteGroup group,
                           final @NonNull Route @NotNull ... routes) {
        for (val route : routes) {
            route.group(group);
        }
    }

}
