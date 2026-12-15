package epic.lobby.domain;

import java.util.Optional;

public record Member(PlayerId playerId, LobbyHero selectedHero) {

    public Member {
        if (playerId == null) {
            throw new InvalidIdentifierException("playerId");
        }
    }

    public static Member withoutHero(PlayerId playerId) {
        return new Member(playerId, null);
    }

    public Optional<LobbyHero> hero() {
        return Optional.ofNullable(selectedHero);
    }

    public boolean is(PlayerId player) {
        return playerId.equals(player);
    }

    public Member select(LobbyHero hero) {
        return new Member(playerId, hero);
    }
}
