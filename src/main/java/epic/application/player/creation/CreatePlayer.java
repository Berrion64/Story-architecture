package epic.application.player.creation;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.PlayerName;
import epic.domain.player.repository.PlayerRepository;

public final class CreatePlayer {

    private final PlayerRepository repository;

    public CreatePlayer(PlayerRepository repository) {
        this.repository = repository;
    }

    public Player execute(String name) {
        Player player = new Player(PlayerId.generate(), new PlayerName(name));
        repository.save(player);
        return player;
    }
}
