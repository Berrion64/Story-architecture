package epic;

import epic.journal.Evenement;
import epic.journal.Journal;
import epic.journal.JournalMemoire;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Journal des événements (§16 du PDF) : le contrat {@code logEvenement(partieId, message)} que B, C et D utilisent. */
class JournalMemoireTest {
    private static final Instant MAINTENANT = Instant.parse("2026-01-01T12:00:00Z");

    private final Journal journal = new JournalMemoire(Clock.fixed(MAINTENANT, ZoneOffset.UTC));

    private List<String> messages(String partieId) {
        return journal.consulter(partieId).stream().map(Evenement::message).toList();
    }

    @Test void lesEvenementsSontConservesDansLOrdreChronologique() {
        journal.logEvenement("p1", "Le combat commence.");
        journal.logEvenement("p1", "Eldrin obtient une initiative de 17.");
        journal.logEvenement("p1", "Les héros remportent la rencontre.");

        assertEquals(List.of("Le combat commence.", "Eldrin obtient une initiative de 17.",
                "Les héros remportent la rencontre."), messages("p1"));
    }

    @Test void chaqueEvenementPorteUnNumeroDOrdreEtUnHorodatage() {
        journal.logEvenement("p1", "a");
        journal.logEvenement("p1", "b");

        List<Evenement> evenements = journal.consulter("p1");

        assertEquals(1, evenements.get(0).numero());
        assertEquals(2, evenements.get(1).numero());
        assertEquals(MAINTENANT, evenements.get(0).horodatage());
    }

    @Test void chaquePartieAsonPropreJournal() {
        journal.logEvenement("p1", "a");
        journal.logEvenement("p1", "b");
        journal.logEvenement("p2", "c");

        assertEquals(List.of("a", "b"), messages("p1"));
        assertEquals(List.of("c"), messages("p2"));
        assertEquals(1, journal.consulter("p2").get(0).numero());
    }

    @Test void unePartieSansEvenementADeJournalVide() {
        assertTrue(journal.consulter("inconnue").isEmpty());
    }

    @Test void laListeRetourneeEstUnInstantaneQuiNeSeModifiePasToutSeul() {
        journal.logEvenement("p1", "a");
        List<Evenement> instantane = journal.consulter("p1");

        journal.logEvenement("p1", "b");

        assertEquals(1, instantane.size());
        assertThrows(UnsupportedOperationException.class, () -> instantane.add(instantane.get(0)));
    }

    @Test void unMessageOuUnePartieAbsentsSontRefuses() {
        assertThrows(NullPointerException.class, () -> journal.logEvenement("p1", null));
        assertThrows(NullPointerException.class, () -> journal.logEvenement(null, "a"));
    }
}
