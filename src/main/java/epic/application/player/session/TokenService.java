package epic.application.player.session;

import epic.domain.player.identity.PlayerId;

import java.util.Optional;

public interface TokenService {

    String issue(PlayerId playerId);

    Optional<PlayerId> verify(String token);
}
