package epic;

import epic.domain.erreur.ValeurRequiseException;
import epic.domain.journal.Evenement;
import epic.domain.journal.Journal;
import epic.domain.journal.Page;
import epic.domain.journal.Pagination;
import epic.domain.journal.PaginationInvalideException;
import epic.infrastructure.JournalMemoire;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JournalMemoireTest {
    private static final Instant MAINTENANT = Instant.parse("2026-01-01T12:00:00Z");
    private static final Pagination TOUT = new Pagination(0, Pagination.TAILLE_MAX);

    private final Journal journal = new JournalMemoire(Clock.fixed(MAINTENANT, ZoneOffset.UTC));

    private List<String> messages(String partieId, Pagination pagination) {
        return journal.consulter(partieId, pagination).elements().stream().map(Evenement::message).toList();
    }

    @Test void lesEvenementsSontConservesDansLOrdreChronologique() {
        journal.logEvenement("p1", "Le combat commence.");
        journal.logEvenement("p1", "Eldrin obtient une initiative de 17.");
        journal.logEvenement("p1", "Les héros remportent la rencontre.");

        assertEquals(List.of("Le combat commence.", "Eldrin obtient une initiative de 17.",
                "Les héros remportent la rencontre."), messages("p1", TOUT));
    }

    @Test void chaqueEvenementPorteUnNumeroDOrdreEtUnHorodatage() {
        journal.logEvenement("p1", "a");
        journal.logEvenement("p1", "b");

        List<Evenement> evenements = journal.consulter("p1", TOUT).elements();

        assertEquals(1, evenements.get(0).numero());
        assertEquals(2, evenements.get(1).numero());
        assertEquals(MAINTENANT, evenements.get(0).horodatage());
    }

    @Test void chaquePartieASonPropreJournal() {
        journal.logEvenement("p1", "a");
        journal.logEvenement("p2", "c");

        assertEquals(List.of("a"), messages("p1", TOUT));
        assertEquals(List.of("c"), messages("p2", TOUT));
    }

    @Test void unePartieSansEvenementADeJournalVide() {
        Page<Evenement> page = journal.consulter("inconnue", TOUT);

        assertTrue(page.elements().isEmpty());
        assertEquals(0, page.totalPages());
    }

    @Test void leJournalEstPagine_avecLeTotalEtLeNombreDePages() {
        for (int numero = 1; numero <= 5; numero++) {
            journal.logEvenement("p1", "e" + numero);
        }

        Page<Evenement> deuxieme = journal.consulter("p1", new Pagination(1, 2));

        assertEquals(List.of("e3", "e4"), deuxieme.elements().stream().map(Evenement::message).toList());
        assertEquals(5, deuxieme.totalElements());
        assertEquals(3, deuxieme.totalPages());
        assertTrue(journal.consulter("p1", new Pagination(9, 2)).elements().isEmpty());
    }

    @Test void uneMauvaisePaginationEstRefusee() {
        assertThrows(PaginationInvalideException.class, () -> new Pagination(-1, 20));
        assertThrows(PaginationInvalideException.class, () -> new Pagination(0, 0));
        assertThrows(PaginationInvalideException.class, () -> new Pagination(0, Pagination.TAILLE_MAX + 1));
    }

    @Test void unMessageOuUnePartieAbsentsSontRefuses() {
        assertThrows(ValeurRequiseException.class, () -> journal.logEvenement("p1", null));
        assertThrows(ValeurRequiseException.class, () -> journal.logEvenement(null, "a"));
    }
}
