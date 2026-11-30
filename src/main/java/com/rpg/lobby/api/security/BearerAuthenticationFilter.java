package com.rpg.lobby.api.security;

import com.rpg.lobby.api.dto.ErrorResponse;
import com.rpg.lobby.application.port.TokenVerifier;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.IOException;

@Priority(Priorities.AUTHENTICATION)
public class BearerAuthenticationFilter implements ContainerRequestFilter {
    private final TokenVerifier tokenVerifier;

    public BearerAuthenticationFilter(TokenVerifier tokenVerifier) {
        this.tokenVerifier = tokenVerifier;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String authorization = requestContext.getHeaderString("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            abortUnauthenticated(requestContext);
            return;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        String playerId = tokenVerifier.joueurPourJeton(token).orElse(null);
        if (playerId == null || playerId.isBlank()) {
            abortUnauthenticated(requestContext);
            return;
        }
        requestContext.setSecurityContext(new PlayerSecurityContext(
                playerId,
                requestContext.getSecurityContext().isSecure()
        ));
    }

    private void abortUnauthenticated(ContainerRequestContext requestContext) {
        requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse("NOT_AUTHENTICATED", "Un jeton Bearer valide est requis."))
                .build());
    }
}
