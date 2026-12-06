package epic.domain.player.repository;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.PlayerId;

import java.util.Optional;

// TODO(B) : Utiliser le même dépôt de joueurs pour la gestion du lobby.
public interface PlayerRepository {

    void save(Player player);

    Optional<Player> findById(PlayerId id);
}
