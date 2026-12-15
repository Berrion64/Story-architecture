package epic.api.security;

import epic.application.player.session.NotAuthenticatedException;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.container.ContainerRequestContext;

public final class AuthenticatedPlayer {

    private AuthenticatedPlayer() {
    }

    public static PlayerId of(ContainerRequestContext context) {
        Object property = context.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);

        return property instanceof PlayerId id ? id : null;
    }

    public static PlayerId required(ContainerRequestContext context) {
        PlayerId player = of(context);

        if (player == null) {
            throw new NotAuthenticatedException();
        }

        return player;
    }
}
