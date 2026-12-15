package epic.application.player.session;

import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class BearerTokenAuthenticator {

    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenService tokenService;

    public BearerTokenAuthenticator(TokenService tokenService) {
        this.tokenService = Objects.requireNonNull(tokenService);
    }

    public PlayerId authenticate(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.length() <= BEARER_PREFIX.length()) {
            throw new NotAuthenticatedException();
        }
        if (!authorizationHeader.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            throw new NotAuthenticatedException();
        }
        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new NotAuthenticatedException();
        }
        return tokenService.verify(token).orElseThrow(NotAuthenticatedException::new);
    }
}
