package epic.lobby.application;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyRepository;

import java.util.Comparator;
import java.util.List;

public class ListJoinableLobbiesUseCase {
    private final LobbyRepository lobbies;

    public ListJoinableLobbiesUseCase(LobbyRepository lobbies) {
        this.lobbies = lobbies;
    }

    public List<LobbySummaryOutput> execute() {
        return lobbies.findAll().stream()
                .filter(Lobby::isJoinable)
                .map(ListJoinableLobbiesUseCase::summaryOf)
                .sorted(Comparator.comparing(LobbySummaryOutput::id))
                .toList();
    }

    private static LobbySummaryOutput summaryOf(Lobby lobby) {
        return new LobbySummaryOutput(lobby.id().value(), lobby.hostId().value(), lobby.playerCount(),
                Lobby.MAX_PLAYERS);
    }
}
