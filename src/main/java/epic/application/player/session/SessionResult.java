package epic.application.player.session;

import epic.domain.player.identity.PlayerId;

public record SessionResult(PlayerId playerId, String token) {}
