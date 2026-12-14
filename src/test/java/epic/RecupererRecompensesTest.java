package epic;

import epic.application.recompense.RecompensesOutput;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.partie.Rencontre;
import epic.domain.progression.ExperienceNegativeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecupererRecompensesTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Hero guerrier;
    private Hero mage;
    private Hero clerc;

    @BeforeEach void preparerUnGroupeDeTrois() {
        guerrier = jeu.hero(HeroClass.WARRIOR);
        mage = jeu.hero(HeroClass.MAGE);
        clerc = jeu.hero(HeroClass.CLERIC);
        jeu.partie("p1", guerrier, mage, clerc);
    }

    @Test void lXpEstDistribueeEgalementAuxHerosDuGroupe_divisionEntiere() {
        jeu.rencontreRemportee("p1", "orc", 100);

        RecompensesOutput resultat = jeu.recuperer("p1", "orc");

        assertEquals(33, guerrier.getExperience());
        assertEquals(33, mage.getExperience());
        assertEquals(33, clerc.getExperience());
        assertEquals(3, resultat.experience().size());
    }

    @Test void unHerosHorsCombatRecoitLaMemePartDeLXp_etResteAZeroPv() {
        HeroMock.blesser(guerrier, 0);
        jeu.rencontreRemportee("p1", "troll", 300);

        jeu.recuperer("p1", "troll");

        assertEquals(100, guerrier.getExperience());
        assertEquals(0, guerrier.getHitPoints().current());
    }

    @Test void uneRencontreQuiFaitMonterDeNiveau_augmenteLesPvMax() {
        Hero seul = jeu.hero(HeroClass.WARRIOR);
        jeu.partie("p2", seul);
        jeu.rencontreRemportee("p2", "troll", 300);

        RecompensesOutput resultat = jeu.recuperer("p2", "troll");

        assertEquals(2, seul.getLevel());
        assertEquals(22, seul.getHitPoints().max());
        assertEquals(2, resultat.experience().get(0).nouveauNiveau());
    }

    @Test void leButinEstMisEnAttente_ilNEstPasDonneAutomatiquementAUnHeros() {
        jeu.rencontreRemportee("p1", "patrouille", 150, "potion_soin", "dague");

        RecompensesOutput resultat = jeu.recuperer("p1", "patrouille");

        assertEquals(2, resultat.butin().size());
        assertEquals("Potion de soin", resultat.butin().get(0).objet().nom());
        assertEquals(2, jeu.consulterButin("p1").size());
        for (Hero heros : List.of(guerrier, mage, clerc)) {
            assertEquals(0, heros.nombreObjets());
        }
    }

    @Test void uneRencontreSansButinNeMetRienEnAttente() {
        jeu.rencontreRemportee("p1", "patrouille", 150);

        assertTrue(jeu.recuperer("p1", "patrouille").butin().isEmpty());
    }

    @Test void lesRecompensesNeSontRecuperablesQuUneSeuleFois() {
        jeu.rencontreRemportee("p1", "orc", 300, "potion_soin");
        jeu.recuperer("p1", "orc");

        CodeErreur code = Erreurs.codeDe(() -> jeu.recuperer("p1", "orc"));

        assertEquals(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, code);
        assertEquals(100, guerrier.getExperience());
        assertEquals(1, jeu.consulterButin("p1").size());
    }

    @Test void laMemeRencontreDansUneAutrePartieEstRecuperableIndependamment() {
        Hero autre = jeu.hero(HeroClass.CLERIC);
        jeu.partie("p2", autre);
        jeu.rencontreRemportee("p1", "orc", 100);
        jeu.rencontreRemportee("p2", "orc", 100);

        jeu.recuperer("p1", "orc");
        jeu.recuperer("p2", "orc");

        assertEquals(100, autre.getExperience());
    }

    @Test void uneRencontreNonRemportee_nAccordeRien() {
        CodeErreur code = Erreurs.codeDe(() -> jeu.recuperer("p1", "inconnue"));

        assertEquals(CodeErreur.RENCONTRE_NON_REMPORTEE, code);
        assertEquals(0, guerrier.getExperience());
    }

    @Test void unePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.recuperer("inconnue", "orc")));
    }

    @Test void uneCleDeButinInconnue_nAccordeRien_etNeMarquePasLaRencontreRecuperee() {
        jeu.rencontreRemportee("p1", "bizarre", 300, "excalibur");

        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> jeu.recuperer("p1", "bizarre")));
        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> jeu.recuperer("p1", "bizarre")));
        assertEquals(0, guerrier.getExperience());
        assertTrue(jeu.consulterButin("p1").isEmpty());
    }

    @Test void uneRencontreNePeutPasAvoirUneXpNegativeNiUnButinAbsent() {
        assertThrows(ExperienceNegativeException.class, () -> new Rencontre("r", "R", -1, List.of()));
        assertTrue(new Rencontre("r", "R", 0, null).butin().isEmpty());
    }

    @Test void lesRecompensesSontJournalisees_xpNiveauEtButin() {
        Hero seul = jeu.hero(HeroClass.WARRIOR);
        jeu.partie("p2", seul);
        jeu.rencontreRemportee("p2", "troll", 300, "hache");

        jeu.recuperer("p2", "troll");

        List<String> journal = jeu.messagesDuJournal("p2");
        assertEquals(4, journal.size());
        assertTrue(journal.get(0).contains("récompenses"));
        assertEquals(seul.getName().value() + " gagne 300 XP", journal.get(1));
        assertEquals(seul.getName().value() + " passe au niveau 2 (+8 PV max)", journal.get(2));
        assertEquals("Butin obtenu : Hache (à attribuer à un héros)", journal.get(3));
    }
}
