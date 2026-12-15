package epic.domain.player.security;

public interface PasswordHasher {

    PasswordHash hash(RawPassword rawPassword);

    boolean matches(String rawPassword, PasswordHash passwordHash);
}
