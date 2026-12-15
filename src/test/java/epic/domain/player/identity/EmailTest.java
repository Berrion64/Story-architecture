package epic.domain.player.identity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {
    @Test
    void shouldAcceptValidEmail() {
        System.out.println("[EmailTest#shouldAcceptValidEmail] 1. Validation du courriel 'Aria.Mage+1@Mail.com'");
        Email email = new Email("Aria.Mage+1@Mail.com");
        assertEquals("Aria.Mage+1@Mail.com", email.value());
        assertEquals("aria.mage+1@mail.com", email.uniquenessKey());
        System.out.println("[EmailTest#shouldAcceptValidEmail]    -> OK: courriel valide, cle = " + email.uniquenessKey());
    }

    @Test
    void shouldRejectInvalidEmails() {
        System.out.println("[EmailTest#shouldRejectInvalidEmails] 1. Rejet des courriels invalides");
        for (String invalid : new String[]{null, "", "aria", "aria@mail", "@mail.com", "aria @mail.com"}) {
            assertThrows(IllegalArgumentException.class, () -> new Email(invalid));
            System.out.println("[EmailTest#shouldRejectInvalidEmails]    -> OK: rejete '" + invalid + "'");
        }
    }
}
