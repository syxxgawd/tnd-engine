package net.mexish.tnd.route;

import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.QueryStringDecoder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.mexish.libs.commons.util.ModernReferenceMap;
import net.mexish.libs.commons.util.NuclearReferenceMap;
import net.mexish.tnd.context.RequestProcessingContext;
import net.mexish.tnd.exception.RouteMissingException;
import net.mexish.tnd.exception.UnauthorizedException;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class RouteManager {

    Map<HttpMethod, NuclearReferenceMap<String, Route>> routes =
            new ConcurrentHashMap<>();

    public Route routeGet(final @NonNull Route route) {
        synchronized (routes) {
            val map = routes.getOrDefault(HttpMethod.GET, NuclearReferenceMap.create(ModernReferenceMap.RefType.STRONG, ModernReferenceMap.RefType.STRONG));
            map.put(route.path(), route);
            routes.put(HttpMethod.GET, map);
        }

        return route;
    }

    public Route routePost(final @NonNull Route route) {
        synchronized (routes) {
            val map = routes.getOrDefault(HttpMethod.POST, NuclearReferenceMap.create(ModernReferenceMap.RefType.STRONG, ModernReferenceMap.RefType.STRONG));
            map.put(route.path(), route);
            routes.put(HttpMethod.POST, map);
        }

        return route;
    }

    public void execute(final @NonNull RequestProcessingContext ctx)
            throws RouteMissingException, UnauthorizedException {
        val req = ctx.raw();
        val map = routes.get(req.method());

        if (map == null) {
            throw new RouteMissingException();
        }

        val decoder = new QueryStringDecoder(req.uri());
        val path = decoder.path();
        val proc = map.get(path);

        if (proc == null) {
            throw new RouteMissingException();
        }

        proc.execute(ctx);
    }

}
