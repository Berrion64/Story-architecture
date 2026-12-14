package epic;

import epic.application.repos.EtatReposOutput;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.partie.Partie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EffectuerReposTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Hero guerrier;
    private Hero mage;
    private Partie partie;

    @BeforeEach void preparerUnGroupeEprouve() {
        guerrier = jeu.hero(HeroClass.WARRIOR);
        mage = jeu.hero(HeroClass.MAGE);
        partie = jeu.partie("p1", guerrier, mage);
        HeroMock.blesser(guerrier, 3);
        HeroMock.blesser(mage, 0);
        mage.spendMagic(9);
    }

    @Test void leReposRestaureTousLesPv_ycomprisCeuxDUnHerosHorsCombat() {
        jeu.reposer("p1");

        assertEquals(guerrier.getHitPoints().max(), guerrier.getHitPoints().current());
        assertEquals(mage.getHitPoints().max(), mage.getHitPoints().current());
    }

    @Test void leReposRestaureTousLesPointsDeMagie() {
        jeu.reposer("p1");

        assertEquals(10, mage.getMagicPoints().current());
    }

    @Test void leReposRetourneLEtatDeChaqueHeros() {
        List<EtatReposOutput> etats = jeu.reposer("p1");

        assertEquals(2, etats.size());
        assertEquals(guerrier.getId().toString(), etats.get(0).herosId());
        assertEquals(guerrier.getHitPoints().max(), etats.get(0).pvActuels());
        assertEquals(10, etats.get(1).magieActuelle());
    }

    @Test void leReposEstJournalise() {
        jeu.reposer("p1");

        assertEquals(1, jeu.messagesDuJournal("p1").size());
        assertTrue(jeu.messagesDuJournal("p1").get(0).contains("repos"));
    }

    @Test void leReposEstInterditPendantUnCombat_etRienNeChange() {
        partie.demarrerCombat("combat-1");

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, Erreurs.codeDe(() -> jeu.reposer("p1")));

        assertEquals(3, guerrier.getHitPoints().current());
        assertEquals(1, mage.getMagicPoints().current());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void leReposRedevientPossibleQuandLeCombatEstTermine() {
        partie.demarrerCombat("combat-1");
        partie.terminerCombat();

        assertEquals(2, jeu.reposer("p1").size());
    }

    @Test void uneFoisLaPartieTerminee_leReposNeRessuscitePersonne() {
        partie.terminer();

        assertEquals(CodeErreur.PARTIE_TERMINEE, Erreurs.codeDe(() -> jeu.reposer("p1")));
        assertEquals(0, mage.getHitPoints().current());
    }

    @Test void unePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.reposer("inconnue")));
    }
}
