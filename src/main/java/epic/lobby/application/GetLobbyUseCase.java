package epic.lobby.application;

import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;

public class GetLobbyUseCase {

    private final LobbyRepository lobbies;
    private final LobbyOutputAssembler assembler;

    public GetLobbyUseCase(
            LobbyRepository lobbies,
            LobbyOutputAssembler assembler
    ) {
        this.lobbies = lobbies;
        this.assembler = assembler;
    }

    public LobbyOutput execute(LobbyId lobbyId) {
        synchronized (lobbies) {
            return assembler.from(lobbies.get(lobbyId));
        }
    }
}