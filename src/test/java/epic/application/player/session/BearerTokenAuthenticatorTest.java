package epic.application.player.session;

import epic.domain.player.identity.PlayerId;
import epic.infrastructure.security.HmacJwtTokenService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BearerTokenAuthenticatorTest {
    @Test
    void authenticatesValidBearerTokenAndRejectsMissingOrInvalid() {
        System.out.println("[BearerTokenAuthenticatorTest] 1. Emission d'un jeton valide");
        var tokens = new HmacJwtTokenService();
        var auth = new BearerTokenAuthenticator(tokens);
        var playerId = PlayerId.generate();
        String token = tokens.issue(playerId);

        assertEquals(playerId, auth.authenticate("Bearer " + token));
        System.out.println("[BearerTokenAuthenticatorTest]    -> OK: Bearer token identifie " + playerId);

        System.out.println("[BearerTokenAuthenticatorTest] 2. Rejet sans en-tete ou avec jeton invalide");
        assertThrows(NotAuthenticatedException.class, () -> auth.authenticate(null));
        assertThrows(NotAuthenticatedException.class, () -> auth.authenticate("Basic abc"));
        assertThrows(NotAuthenticatedException.class, () -> auth.authenticate("Bearer invalid.token.here"));
        System.out.println("[BearerTokenAuthenticatorTest]    -> OK: NotAuthenticatedException levee");
    }
}
