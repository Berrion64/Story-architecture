package epic.lobby.application;

import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerDirectory;
import epic.lobby.domain.PlayerId;

public class JoinLobbyUseCase {

    private final LobbyRepository lobbies;
    private final PlayerDirectory players;
    private final LobbyOutputAssembler assembler;

    public JoinLobbyUseCase(
            LobbyRepository lobbies,
            PlayerDirectory players,
            LobbyOutputAssembler assembler
    ) {
        this.lobbies = lobbies;
        this.players = players;
        this.assembler = assembler;
    }

    public LobbyOutput execute(
            LobbyId lobbyId,
            PlayerId player
    ) {
        synchronized (lobbies) {
            Lobby lobby = lobbies.get(lobbyId);

            players.pseudonymOf(player);

            requireNotInAnotherOpenLobby(player, lobbyId);

            lobby.join(player);

            lobbies.save(lobby);

            return assembler.from(lobby);
        }
    }

    private void requireNotInAnotherOpenLobby(
            PlayerId player,
            LobbyId lobbyId
    ) {
        lobbies.findOpenLobbyOf(player)
                .filter(lobby -> !lobby.id().equals(lobbyId))
                .ifPresent(lobby -> {
                    throw new AlreadyInLobbyException(
                            player,
                            lobby.id()
                    );
                });
    }
}