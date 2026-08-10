package net.mexish.tnd.route;

import lombok.NonNull;
import lombok.experimental.NonFinal;
import net.mexish.tnd.middleware.MiddleWare;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;

public abstract class PageManager extends RouteManager {

    @NonFinal Path pageDir = Paths.get(".");

    /**
     * registers a page within the route manager
     * @param fileName the HTML file name (without its extension)
     * @param path the actual route/path for the page to be registered to
     * @param middleWare the middleware provider, if {@code null}, all requests will be processed directly
     * @return the {@link Route} instantiated for the page
     */
    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path,
                              final MiddleWare middleWare,
                              final ExecutorService executor) {
        return routeGet(Route.builder()
                .path(path)
                .middleWare(middleWare)
                .executor(executor)
                .process(ctx -> ctx.respondWithHtml(pageDir.resolve(fileName + ".html")))
                .build());
    }

    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path,
                              final ExecutorService executor) {
        return registerPage(fileName, path, null, executor);
    }

    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path) {
        return registerPage(fileName, path, null);
    }

    public void setPageLocation(final @NonNull Path path) {
        pageDir = path;
    }

}
