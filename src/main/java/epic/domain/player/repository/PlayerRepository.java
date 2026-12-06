package epic.domain.player.repository;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;

import java.util.Optional;

// TODO(B) : Utiliser le même dépôt de joueurs pour la gestion du lobby.
public interface PlayerRepository {

    void save(Player player);

    Optional<Player> findById(PlayerId id);

    Optional<Player> findByEmail(Email email);

    boolean existsByPseudonym(Pseudonym pseudonym);

    boolean existsByEmail(Email email);
}
