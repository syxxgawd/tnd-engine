package net.mexish.tnd.route;

import lombok.NonNull;
import lombok.experimental.NonFinal;
import net.mexish.tnd.auth.AuthProvider;

import java.nio.file.Path;
import java.nio.file.Paths;

public abstract class PageManager extends RouteManager {

    @NonFinal Path pageDir = Paths.get(".");

    /**
     * registers a page within the route manager
     * @param fileName the HTML file name (without its extension)
     * @param path the actual route/path for the page to be registered to
     * @param auth the authentication provider, if {@code null}, all requests will be allowed
     * @return the {@link Route} instantiated for the page
     */
    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path,
                              final AuthProvider auth,
                              final boolean async) {
        return routeGet(Route.builder()
                .path(path)
                .auth(auth)
                .async(async)
                .process(ctx -> ctx.respondWithHtml(pageDir.resolve(fileName + ".html")))
                .build());
    }

    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path,
                              final boolean async) {
        return registerPage(fileName, path, null, async);
    }

    public Route registerPage(final @NonNull String fileName,
                              final @NonNull String path) {
        return registerPage(fileName, path, true);
    }

    public void setPageLocation(final @NonNull Path path) {
        pageDir = path;
    }

}
