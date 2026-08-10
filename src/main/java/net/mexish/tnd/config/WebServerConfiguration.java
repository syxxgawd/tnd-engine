package net.mexish.tnd.config;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author mexish
 */
@FieldDefaults(level = AccessLevel.PRIVATE)
@Accessors(fluent = true)
@AllArgsConstructor
@Getter
@Setter
public final class WebServerConfiguration {
    String sockName;
    String host;
    int port;

    Path pageDir;

    boolean suppressUnauthorized;

    int zeroCopyThreshold;

    public WebServerConfiguration(final @Nullable String sockName,
                                  final @Nullable String host,
                                  final int port) {
        this(sockName, host, port, Paths.get("."), false, 8192);
    }

    public WebServerConfiguration(final @NotNull String sockName) {
        this(sockName, null, -1);
    }

    public WebServerConfiguration(final @NotNull String host,
                                  final int port) {
        this(null, host, port);
    }

    public WebServerConfiguration(final int port) {
        this("127.0.0.1", port);
    }

    @Contract("_ -> new")
    public static @NotNull WebServerConfiguration localTcp(final int port) {
        return new WebServerConfiguration(port);
    }

    @Contract("_, _ -> new")
    public static @NotNull WebServerConfiguration tcp(final @NonNull String host,
                                                      final int port) {
        return new WebServerConfiguration(host, port);
    }

    @Contract("_ -> new")
    public static @NotNull WebServerConfiguration uds(final @NonNull String sockName) {
        return new WebServerConfiguration(sockName, null, -1);
    }

}
