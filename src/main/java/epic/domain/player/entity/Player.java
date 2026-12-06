package epic.domain.player.entity;

import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.security.PasswordHash;

import java.util.Objects;

public final class Player {

    private final PlayerId id;
    private final Pseudonym pseudonym;
    private final Email email;
    private final PasswordHash passwordHash;

    public Player(PlayerId id, Pseudonym pseudonym, Email email, PasswordHash passwordHash) {
        this.id = Objects.requireNonNull(id, "Player ID is required");
        this.pseudonym = Objects.requireNonNull(pseudonym, "Pseudonym is required");
        this.email = Objects.requireNonNull(email, "Email is required");
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required");
    }

    public PlayerId getId() {
        return id;
    }

    public Pseudonym getPseudonym() {
        return pseudonym;
    }

    public Email getEmail() {
        return email;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    @Override
    public boolean equals(Object object) {
        return this == object || (object instanceof Player other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
