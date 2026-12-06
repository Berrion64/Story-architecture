package epic.application.player.session;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHasher;

import java.util.Objects;

public final class Login {

    private final PlayerRepository players;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;

    public Login(PlayerRepository players, PasswordHasher passwordHasher, TokenService tokenService) {
        this.players = Objects.requireNonNull(players);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenService = Objects.requireNonNull(tokenService);
    }

    public SessionResult execute(LoginCommand command) {
        if (command == null
                || command.email() == null
                || command.email().isBlank()
                || command.password() == null
                || command.password().isEmpty()) {
            throw new IllegalArgumentException("Email and password are required");
        }

        Email email = parseEmailOrReject(command.email());
        Player player = players.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordHasher.matches(command.password(), player.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = tokenService.issue(player.getId());
        return new SessionResult(player.getId(), token);
    }

    private Email parseEmailOrReject(String rawEmail) {
        try {
            return new Email(rawEmail);
        } catch (IllegalArgumentException invalidFormat) {
            throw new InvalidCredentialsException();
        }
    }
}
