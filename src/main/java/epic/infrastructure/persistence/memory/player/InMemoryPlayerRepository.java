package epic.infrastructure.persistence.memory.player;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.repository.DuplicateEmailException;
import epic.domain.player.repository.DuplicatePseudonymException;
import epic.domain.player.repository.PlayerRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<PlayerId, Player> playersById = new HashMap<>();
    private final Map<String, Player> playersByEmail = new HashMap<>();
    private final Map<String, Player> playersByPseudonym = new HashMap<>();

    @Override
    public synchronized void save(Player player) {
        String pseudonymKey = player.getPseudonym().uniquenessKey();
        String emailKey = player.getEmail().uniquenessKey();

        Player existingWithPseudonym = playersByPseudonym.get(pseudonymKey);
        if (existingWithPseudonym != null && !existingWithPseudonym.getId().equals(player.getId())) {
            throw new DuplicatePseudonymException();
        }
        Player existingWithEmail = playersByEmail.get(emailKey);
        if (existingWithEmail != null && !existingWithEmail.getId().equals(player.getId())) {
            throw new DuplicateEmailException();
        }

        playersById.put(player.getId(), player);
        playersByPseudonym.put(pseudonymKey, player);
        playersByEmail.put(emailKey, player);
    }

    @Override
    public synchronized Optional<Player> findById(PlayerId id) {
        return Optional.ofNullable(playersById.get(id));
    }

    @Override
    public synchronized Optional<Player> findByEmail(Email email) {
        return Optional.ofNullable(playersByEmail.get(email.uniquenessKey()));
    }

    @Override
    public synchronized boolean existsByPseudonym(Pseudonym pseudonym) {
        return playersByPseudonym.containsKey(pseudonym.uniquenessKey());
    }

    @Override
    public synchronized boolean existsByEmail(Email email) {
        return playersByEmail.containsKey(email.uniquenessKey());
    }
}
