package epic.game.infrastructure;

import epic.game.application.port.LobbyGateway;
import epic.game.application.port.LobbySnapshot;
import epic.game.application.port.LobbyMemberSnapshot;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.LobbyState;

import java.util.Optional;

public final class LobbyGatewayAdapter implements LobbyGateway {

    private final LobbyRepository lobbies;

    public LobbyGatewayAdapter(LobbyRepository lobbies) {
        this.lobbies = lobbies;
    }

    @Override
    public Optional<LobbySnapshot> findById(String lobbyId) {
        var lobby = lobbies.get(new LobbyId(lobbyId));

        if (lobby.isClosed()) {
            return Optional.empty();
        }

        return Optional.of(new LobbySnapshot(
                lobby.id().value(),
                lobby.hostId().value(),
                lobby.state() == LobbyState.STARTED,
                lobby.members().stream()
                        .map(member -> new LobbyMemberSnapshot(
                                member.playerId().value(),
                                member.hero()
                                        .map(hero -> hero.id().value())
                                        .orElse(null)
                        ))
                        .toList()
        ));
    }

    @Override
    public void markGameStarted(String lobbyId) {
        var lobby = lobbies.get(new LobbyId(lobbyId));
        lobby.markStarted();
        lobbies.save(lobby);
    }
}