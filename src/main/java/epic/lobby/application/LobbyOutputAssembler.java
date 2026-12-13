package epic.lobby.application;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerDirectory;

public class LobbyOutputAssembler {
    private final PlayerDirectory players;

    public LobbyOutputAssembler(PlayerDirectory players) {
        this.players = players;
    }

    public LobbyOutput from(Lobby lobby) {
        return new LobbyOutput(
                lobby.id().value(),
                lobby.state().name(),
                lobby.hostId().value(),
                lobby.members().stream().map(this::from).toList(),
                lobby.availableSeats());
    }

    private MemberOutput from(Member member) {
        HeroOutput hero = member.hero().map(selected -> new HeroOutput(selected.id().value(), selected.name()))
                .orElse(null);
        return new MemberOutput(member.playerId().value(), players.pseudonymOf(member.playerId()), hero);
    }
}
