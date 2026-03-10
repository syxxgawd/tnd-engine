package net.mexish.tnd.route;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.mexish.tnd.auth.AuthProvider;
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

    boolean async;

    @NonFinal AuthProvider auth;

    private static final ExecutorService EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    public void execute(final @NonNull RequestProcessingContext ctx) throws UnauthorizedException {
        val req = ctx.raw();

        if ((group != null && !group.authProvider().authenticate(req))
                || (auth != null && !auth.authenticate(req))) {
            throw new UnauthorizedException();
        }

        if (async) {
            EXECUTOR.execute(() -> process.accept(ctx));
        } else {
            process.accept(ctx);
        }
    }

}
