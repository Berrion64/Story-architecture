package epic.lobby.infrastructure;

import epic.application.player.session.BearerTokenAuthenticator;
import epic.lobby.application.Authentication;
import epic.lobby.application.NotAuthenticatedException;
import epic.lobby.domain.PlayerId;

public final class AuthenticationAdapter implements Authentication {

    private final BearerTokenAuthenticator authenticator;

    public AuthenticationAdapter(BearerTokenAuthenticator authenticator) {
        this.authenticator = authenticator;
    }

    @Override
    public PlayerId identify(String authorizationHeader) {
        try {
            var playerId = authenticator.authenticate(authorizationHeader);
            return new PlayerId(playerId.toString());
        } catch (epic.application.player.session.NotAuthenticatedException exception) {
            throw new NotAuthenticatedException();
        }
    }
}
