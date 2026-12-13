package epic.lobby.application;

import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerId;

public class CreateLobbyUseCase {
    private final LobbyRepository lobbies;
    private final LobbyOutputAssembler assembler;

    public CreateLobbyUseCase(LobbyRepository lobbies, LobbyOutputAssembler assembler) {
        this.lobbies = lobbies;
        this.assembler = assembler;
    }

    public synchronized LobbyOutput execute(PlayerId host) {
        requireNotInAnotherOpenLobby(host);
        Lobby lobby = Lobby.open(lobbies.nextId(), host);
        lobbies.save(lobby);
        return assembler.from(lobby);
    }

    private void requireNotInAnotherOpenLobby(PlayerId player) {
        lobbies.findOpenLobbyOf(player).ifPresent(lobby -> {
            throw new AlreadyInLobbyException(player, lobby.id());
        });
    }
}
