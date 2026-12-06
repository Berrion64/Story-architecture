package epic.api.security;

import epic.application.player.session.BearerTokenAuthenticator;
import epic.domain.player.identity.PlayerId;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;

@Priority(Priorities.AUTHENTICATION)
public final class AuthenticationFilter implements ContainerRequestFilter {

    public static final String AUTHENTICATED_PLAYER_ID = "authenticatedPlayerId";

    private final BearerTokenAuthenticator authenticator;

    public AuthenticationFilter(BearerTokenAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (isPublicEndpoint(requestContext)) {
            return;
        }
        String authorization = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        PlayerId authenticated = authenticator.authenticate(authorization);
        requestContext.setProperty(AUTHENTICATED_PLAYER_ID, authenticated);
    }

    private static boolean isPublicEndpoint(ContainerRequestContext requestContext) {
        if (!"POST".equalsIgnoreCase(requestContext.getMethod())) {
            return false;
        }
        String path = normalizePath(requestContext.getUriInfo().getPath());
        return "players".equals(path) || "sessions".equals(path);
    }

    private static String normalizePath(String rawPath) {
        String trimmed = rawPath == null ? "" : rawPath;
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
