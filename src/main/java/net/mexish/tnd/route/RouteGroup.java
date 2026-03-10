package net.mexish.tnd.route;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import net.mexish.tnd.auth.AuthProvider;
import net.mexish.tnd.context.RequestProcessingContext;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * @author mexish
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Accessors(fluent = true)
@RequiredArgsConstructor
@Getter
public final class RouteGroup {
    Consumer<RequestProcessingContext> proc;
    AuthProvider authProvider;

    @Contract("_, _ -> new")
    public static @NotNull RouteGroup of(final Consumer<RequestProcessingContext> proc,
                                         final AuthProvider authProvider) {
        return new RouteGroup(proc, authProvider);
    }

    @Contract("_ -> new")
    public static @NotNull RouteGroup auth(final @NonNull AuthProvider provider) {
        return of(null, provider);
    }
}
