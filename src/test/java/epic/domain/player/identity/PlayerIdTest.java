package epic.domain.player.identity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerIdTest {
    @Test
    void shouldGenerateUniqueIdentifiers() {
        System.out.println("[PlayerIdTest#shouldGenerateUniqueIdentifiers] 1. Génération de deux PlayerId distincts");
        assertNotEquals(PlayerId.generate(), PlayerId.generate());
        System.out.println("[PlayerIdTest#shouldGenerateUniqueIdentifiers]    -> OK: identifiants uniques générés");
    }

    @Test
    void shouldRecreateIdentifierFromString() {
        System.out.println("[PlayerIdTest#shouldRecreateIdentifierFromString] 1. Conversion String <-> PlayerId");
        PlayerId id = PlayerId.generate();
        assertEquals(id, PlayerId.from(id.toString()));
        System.out.println("[PlayerIdTest#shouldRecreateIdentifierFromString]    -> OK: PlayerId reconstruit = " + id);
    }

    @Test
    void shouldRejectNullIdentifier() {
        System.out.println("[PlayerIdTest#shouldRejectNullIdentifier] 1. Rejet d'un UUID null");
        assertThrows(NullPointerException.class, () -> new PlayerId(null));
        System.out.println("[PlayerIdTest#shouldRejectNullIdentifier]    -> OK: NullPointerException levée");
    }

    @Test
    void shouldRejectInvalidIdentifier() {
        System.out.println("[PlayerIdTest#shouldRejectInvalidIdentifier] 1. Rejet d'une chaîne UUID invalide ('invalid-id')");
        assertThrows(IllegalArgumentException.class, () -> PlayerId.from("invalid-id"));
        System.out.println("[PlayerIdTest#shouldRejectInvalidIdentifier]    -> OK: IllegalArgumentException levée");
    }
}
