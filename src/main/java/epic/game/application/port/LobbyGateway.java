package epic.game.application.port;

import java.util.Optional;

public interface LobbyGateway {

    Optional<LobbySnapshot> findById(String lobbyId);

    void markGameStarted(String lobbyId);
}
