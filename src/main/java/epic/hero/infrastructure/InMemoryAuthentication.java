package epic.hero.infrastructure;

import epic.hero.application.Authentication;
import epic.hero.application.NotAuthenticatedException;
import epic.hero.domain.PlayerId;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAuthentication implements Authentication {
    private static final String BEARER = "Bearer ";

    private final Map<String, PlayerId> playersByToken = new ConcurrentHashMap<>();

    public void register(String token, PlayerId playerId) {
        playersByToken.put(token, playerId);
    }

    @Override
    public PlayerId identify(String authorizationHeader) {
        return tokenOf(authorizationHeader)
                .map(playersByToken::get)
                .orElseThrow(NotAuthenticatedException::new);
    }

    private static Optional<String> tokenOf(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER)) {
            return Optional.empty();
        }
        return Optional.of(authorizationHeader.substring(BEARER.length()).trim());
    }
}
