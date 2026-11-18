package epic;

import epic.domaineE.Journal;
import epic.domaineE.Repos;
import epic.modele.EffetTemporaire;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReposJournalTest {
    @BeforeEach void init() { Journal.vider(); }

    @Test void reposRestaurePvMagieEtRetireEffets() {
        Heros h = HerosMock.creer();
        h.setPvActuels(2); h.setMagieMax(5); h.setMagieActuelle(0);
        h.getEffetsActifs().add(new EffetTemporaire("Empoisonné", 2, 1));
        Repos.effectuer(new Partie("p1", List.of()), List.of(h));
        assertEquals(12, h.getPvActuels());
        assertEquals(5, h.getMagieActuelle());
        assertTrue(h.getEffetsActifs().isEmpty());
    }

    @Test void reposInterditEnCombat() {
        Heros h = HerosMock.creer();
        h.setPvActuels(2);
        Partie p = new Partie("p1", List.of());
        p.setCombatActifId("c1");
        var e = assertThrows(ErreurJeu.class, () -> Repos.effectuer(p, List.of(h)));
        assertEquals(CodeErreur.REPOS_INTERDIT_EN_COMBAT, e.getCode());
        assertEquals(2, h.getPvActuels());
    }

    @Test void journal_ordreChronologique_isoleParPartie() {
        Journal.setHorloge(() -> "2026-01-01T00:00:00Z");
        Journal.logEvenement("p1", "a");
        Journal.logEvenement("p1", "b");
        Journal.logEvenement("p2", "c");
        assertEquals("a", Journal.getJournal("p1").get(0).message());
        assertEquals("b", Journal.getJournal("p1").get(1).message());
        assertEquals(1, Journal.getJournal("p2").size());
        assertEquals(0, Journal.getJournal("inconnue").size());
    }
}
