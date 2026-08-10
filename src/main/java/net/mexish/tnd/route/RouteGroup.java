package net.mexish.tnd.route;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import net.mexish.tnd.middleware.MiddleWare;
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
    MiddleWare middleWare;

    @Contract("_, _ -> new")
    public static @NotNull RouteGroup of(final Consumer<RequestProcessingContext> proc,
                                         final MiddleWare middleWare) {
        return new RouteGroup(proc, middleWare);
    }

    @Contract("_ -> new")
    public static @NotNull RouteGroup middleWare(final @NonNull MiddleWare middleWare) {
        return of(null, middleWare);
    }
}
