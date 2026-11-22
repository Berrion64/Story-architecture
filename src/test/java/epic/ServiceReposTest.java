package epic;

import epic.modele.ClasseHeros;
import epic.modele.EffetTemporaire;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.repos.ServiceRepos.EtatRepos;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Repos entre les combats (§15 du PDF). */
class ServiceReposTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Heros guerrier;
    private Heros mage;
    private Partie partie;

    @BeforeEach void preparerUnGroupeEprouve() {
        guerrier = jeu.heros(ClasseHeros.GUERRIER);
        mage = jeu.heros(ClasseHeros.MAGE);
        partie = jeu.partie("p1", guerrier, mage);
        guerrier.setPvActuels(3);
        guerrier.getEffetsActifs().add(new EffetTemporaire("Empoisonné", 2, 1));
        mage.setPvActuels(0);                                               // hors combat
        mage.setMagieMax(10);
        mage.setMagieActuelle(1);
        mage.getEffetsActifs().add(new EffetTemporaire("Étourdi", 1, 0));
    }

    @Test void leReposRestaureTousLesPv_ycomprisCeuxDUnHerosHorsCombat() {
        jeu.repos.effectuer("p1");

        assertEquals(guerrier.getPvMax(), guerrier.getPvActuels());
        assertEquals(mage.getPvMax(), mage.getPvActuels());
    }

    @Test void leReposRestaureTousLesPointsDeMagie() {
        jeu.repos.effectuer("p1");

        assertEquals(10, mage.getMagieActuelle());
    }

    @Test void leReposRetireLesEffetsTemporaires() {
        jeu.repos.effectuer("p1");

        assertTrue(guerrier.getEffetsActifs().isEmpty());
        assertTrue(mage.getEffetsActifs().isEmpty());
    }

    @Test void leReposRetourneLEtatDeChaqueHeros() {
        List<EtatRepos> etats = jeu.repos.effectuer("p1");

        assertEquals(2, etats.size());
        assertEquals(guerrier.getId(), etats.get(0).herosId());
        assertEquals(guerrier.getPvMax(), etats.get(0).pvActuels());
        assertEquals(10, etats.get(1).magieActuelle());
    }

    @Test void leReposEstJournalise() {
        jeu.repos.effectuer("p1");

        assertEquals(1, jeu.messagesDuJournal("p1").size());
        assertTrue(jeu.messagesDuJournal("p1").get(0).contains("repos"));
    }

    @Test void leReposEstInterditPendantUnCombat_etRienNeChange() {
        partie.setCombatActifId("combat-1");

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, Erreurs.codeDe(() -> jeu.repos.effectuer("p1")));

        assertEquals(3, guerrier.getPvActuels());
        assertEquals(1, guerrier.getEffetsActifs().size());
        assertEquals(1, mage.getMagieActuelle());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void leReposRedevientPossibleQuandLeCombatEstTermine() {
        partie.setCombatActifId("combat-1");
        partie.setCombatActifId(null);

        assertEquals(2, jeu.repos.effectuer("p1").size());
    }

    @Test void uneFoisLaPartieTerminee_leReposNeRessuscitePersonne() {
        partie.setTerminee(true);

        assertEquals(CodeErreur.PARTIE_TERMINEE, Erreurs.codeDe(() -> jeu.repos.effectuer("p1")));
        assertEquals(0, mage.getPvActuels());
    }

    @Test void unePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.repos.effectuer("inconnue")));
    }
}
