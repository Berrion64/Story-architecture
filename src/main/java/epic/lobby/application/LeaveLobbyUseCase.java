package epic.lobby.application;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerId;

public class LeaveLobbyUseCase {

    private final LobbyRepository lobbies;

    public LeaveLobbyUseCase(LobbyRepository lobbies) {
        this.lobbies = lobbies;
    }

    public void execute(
            LobbyId lobbyId,
            PlayerId caller,
            PlayerId player
    ) {
        synchronized (lobbies) {
            Lobby lobby = lobbies.get(lobbyId);

            if (!caller.equals(player)) {
                throw new ActingForAnotherPlayerException();
            }

            lobby.leave(player);

            if (lobby.isClosed()) {
                lobbies.delete(lobbyId);
            } else {
                lobbies.save(lobby);
            }
        }
    }
}