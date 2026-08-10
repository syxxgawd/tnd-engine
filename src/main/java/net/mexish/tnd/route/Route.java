package net.mexish.tnd.route;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.mexish.tnd.middleware.MiddleWare;
import net.mexish.tnd.context.RequestProcessingContext;
import net.mexish.tnd.exception.UnauthorizedException;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Accessors(fluent = true)
@Builder
@Getter
@Setter
public final class Route {

    @NonFinal RouteGroup group;

    String path;
    Consumer<RequestProcessingContext> process;

    ExecutorService executor;

    @NonFinal MiddleWare middleWare;

    public void execute(final @NonNull RequestProcessingContext ctx) throws UnauthorizedException {
        if (group != null && group.middleWare() != null) {
            group.middleWare().process(ctx);
        } else if (middleWare != null) {
            middleWare.process(ctx);
        }

        if (ctx.hasResponded()) {
            return;
        }

        if (executor != null) {
            executor.execute(() -> process.accept(ctx));
        } else {
            process.accept(ctx);
        }
    }

}
