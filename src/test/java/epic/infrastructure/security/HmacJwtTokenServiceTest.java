package epic.infrastructure.security;

import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HmacJwtTokenServiceTest {
    @Test
    void issuesAndVerifiesSignedJwt() {
        System.out.println("[HmacJwtTokenServiceTest] 1. Signature et verification d'un jeton HS256");
        var service = new HmacJwtTokenService();
        var id = PlayerId.generate();
        String jwt = service.issue(id);

        assertTrue(jwt.startsWith("eyJ"));
        assertEquals(3, jwt.split("\\.").length);
        assertEquals(id, service.verify(jwt).orElseThrow());
        System.out.println("[HmacJwtTokenServiceTest]    -> OK: JWT valide pour " + id);

        System.out.println("[HmacJwtTokenServiceTest] 2. Rejet d'un jeton altere ou signe avec une autre cle");
        String tampered = jwt.substring(0, jwt.length() - 2) + "xx";
        assertTrue(service.verify(tampered).isEmpty());
        assertTrue(new HmacJwtTokenService().verify(jwt).isEmpty());
        System.out.println("[HmacJwtTokenServiceTest]    -> OK: jetons invalides rejetes");
    }
}
