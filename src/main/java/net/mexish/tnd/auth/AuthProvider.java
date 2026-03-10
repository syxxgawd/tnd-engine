package net.mexish.tnd.auth;

import io.netty.handler.codec.http.FullHttpRequest;
import org.jetbrains.annotations.NotNull;

/**
 * this is a dumb simple example and should instead be implemented as middleware
 * TODO
 * @author mexish
 */
@FunctionalInterface
public interface AuthProvider {

    boolean authenticate(final @NotNull FullHttpRequest request);

}
