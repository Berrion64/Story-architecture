package epic.lobby.application;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyRepository;

import java.util.List;

public class ListLobbiesUseCase {

    private final LobbyRepository lobbies;

    public ListLobbiesUseCase(LobbyRepository lobbies) {
        this.lobbies = lobbies;
    }

    public List<LobbySummaryOutput> execute() {
        synchronized (lobbies) {
            return lobbies.findJoinableLobbies()
                    .stream()
                    .map(this::toOutput)
                    .toList();
        }
    }

    private LobbySummaryOutput toOutput(Lobby lobby) {
        return new LobbySummaryOutput(
                lobby.id().value(),
                lobby.hostId().value(),
                lobby.members().size(),
                Lobby.MAX_PLAYERS
        );
    }
}