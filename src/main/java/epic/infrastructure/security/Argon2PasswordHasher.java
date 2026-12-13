package epic.infrastructure.security;

import com.password4j.Argon2Function;
import com.password4j.Password;
import com.password4j.types.Argon2;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;

public final class Argon2PasswordHasher implements PasswordHasher {

    private static final int MEMORY_KB = 16384;
    private static final int ITERATIONS = 2;
    private static final int PARALLELISM = 1;
    private static final int OUTPUT_LENGTH_BYTES = 32;
    private static final int SALT_LENGTH_BYTES = 16;

    private final Argon2Function argon2 = Argon2Function.getInstance(
            MEMORY_KB,
            ITERATIONS,
            PARALLELISM,
            OUTPUT_LENGTH_BYTES,
            Argon2.ID
    );

    @Override
    public PasswordHash hash(RawPassword rawPassword) {
        String encoded = Password.hash(rawPassword.value())
                .addRandomSalt(SALT_LENGTH_BYTES)
                .with(argon2)
                .getResult();
        return new PasswordHash(encoded);
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        if (rawPassword == null || passwordHash == null) {
            return false;
        }
        return Password.check(rawPassword, passwordHash.value()).with(argon2);
    }
}
