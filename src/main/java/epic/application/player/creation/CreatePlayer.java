package epic.application.player.creation;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.repository.DuplicateEmailException;
import epic.domain.player.repository.DuplicatePseudonymException;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;

import java.util.Objects;

public final class CreatePlayer {

    private final PlayerRepository repository;
    private final PasswordHasher passwordHasher;

    public CreatePlayer(PlayerRepository repository, PasswordHasher passwordHasher) {
        this.repository = Objects.requireNonNull(repository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
    }

    public Player execute(CreatePlayerCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("CreatePlayerCommand is required");
        }
        Pseudonym pseudonym = new Pseudonym(command.pseudonym());
        Email email = new Email(command.email());
        RawPassword rawPassword = new RawPassword(command.password());

        if (repository.existsByPseudonym(pseudonym)) {
            throw new DuplicatePseudonymException();
        }
        if (repository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

        PasswordHash passwordHash = passwordHasher.hash(rawPassword);
        Player player = new Player(PlayerId.generate(), pseudonym, email, passwordHash);
        repository.save(player);
        return player;
    }
}
