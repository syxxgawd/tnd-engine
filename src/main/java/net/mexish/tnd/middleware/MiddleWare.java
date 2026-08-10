package net.mexish.tnd.middleware;

import net.mexish.tnd.context.RequestProcessingContext;
import org.jetbrains.annotations.NotNull;

/**
 * this is a retarded joke of a middleware
 * @author mexish
 */
@FunctionalInterface
public interface MiddleWare {

    void process(final @NotNull RequestProcessingContext ctx);

}
