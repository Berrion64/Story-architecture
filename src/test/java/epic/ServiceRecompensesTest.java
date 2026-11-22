package epic;

import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Rencontre;
import epic.recompenses.ServiceRecompenses.Resultat;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Récupération des récompenses d'une rencontre remportée (§15 et §18 du PDF). */
class ServiceRecompensesTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Heros guerrier;
    private Heros mage;
    private Heros clerc;

    @BeforeEach void preparerUnGroupeDeTrois() {
        guerrier = jeu.heros(ClasseHeros.GUERRIER);
        mage = jeu.heros(ClasseHeros.MAGE);
        clerc = jeu.heros(ClasseHeros.CLERC);
        jeu.partie("p1", guerrier, mage, clerc);
    }

    @Test void lXpEstDistribueeEgalementAuxHerosDuGroupe_divisionEntiere() {
        jeu.rencontreRemportee("p1", "orc", 100);

        Resultat resultat = jeu.recompenses.recuperer("p1", "orc");

        assertEquals(33, guerrier.getXp());                                 // 100 / 3 = 33
        assertEquals(33, mage.getXp());
        assertEquals(33, clerc.getXp());
        assertEquals(3, resultat.experience().size());
    }

    @Test void unHerosHorsCombatRecoitLaMemePartDeLXp_etResteAZeroPv() {
        guerrier.setPvActuels(0);
        jeu.rencontreRemportee("p1", "troll", 300);

        jeu.recompenses.recuperer("p1", "troll");

        assertEquals(100, guerrier.getXp());
        assertEquals(0, guerrier.getPvActuels());
    }

    @Test void uneRencontreQuiFaitMonterDeNiveau_augmenteLesPvMax() {
        Heros seul = jeu.heros(ClasseHeros.GUERRIER);
        jeu.partie("p2", seul);
        jeu.rencontreRemportee("p2", "troll", 300);

        Resultat resultat = jeu.recompenses.recuperer("p2", "troll");

        assertEquals(2, seul.getNiveau());
        assertEquals(22, seul.getPvMax());
        assertEquals(2, resultat.experience().get(0).nouveauNiveau());
    }

    @Test void leButinEstMisEnAttente_ilNEstPasDonneAutomatiquementAUnHeros() {
        jeu.rencontreRemportee("p1", "patrouille", 150, "potion_soin", "dague");

        Resultat resultat = jeu.recompenses.recuperer("p1", "patrouille");

        assertEquals(2, resultat.butin().size());
        assertEquals("Potion de soin", resultat.butin().get(0).objet().nom());
        assertEquals(2, jeu.butin.consulter("p1").size());
        for (Heros heros : List.of(guerrier, mage, clerc)) {
            assertEquals(0, heros.getInventaire().taille());
        }
    }

    @Test void uneRencontreSansButinNeMetRienEnAttente() {
        jeu.rencontreRemportee("p1", "patrouille", 150);

        assertTrue(jeu.recompenses.recuperer("p1", "patrouille").butin().isEmpty());
    }

    @Test void lesRecompensesNeSontRecuperablesQuUneSeuleFois() {
        jeu.rencontreRemportee("p1", "orc", 300, "potion_soin");
        jeu.recompenses.recuperer("p1", "orc");

        CodeErreur code = Erreurs.codeDe(() -> jeu.recompenses.recuperer("p1", "orc"));

        assertEquals(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, code);
        assertEquals(100, guerrier.getXp());                                // pas de double distribution
        assertEquals(1, jeu.butin.consulter("p1").size());
    }

    @Test void laMemeRencontreDansUneAutrePartieEstRecuperableIndependamment() {
        Heros autre = jeu.heros(ClasseHeros.CLERC);
        jeu.partie("p2", autre);
        jeu.rencontreRemportee("p1", "orc", 100);
        jeu.rencontreRemportee("p2", "orc", 100);

        jeu.recompenses.recuperer("p1", "orc");
        jeu.recompenses.recuperer("p2", "orc");

        assertEquals(100, autre.getXp());
    }

    @Test void uneRencontreNonRemportee_nAccordeRien() {
        CodeErreur code = Erreurs.codeDe(() -> jeu.recompenses.recuperer("p1", "inconnue"));

        assertEquals(CodeErreur.RENCONTRE_NON_REMPORTEE, code);
        assertEquals(0, guerrier.getXp());
    }

    @Test void unePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.recompenses.recuperer("inconnue", "orc")));
    }

    @Test void uneCleDeButinInconnue_nAccordeRien_etNeMarquePasLaRencontreRecuperee() {
        jeu.rencontreRemportee("p1", "bizarre", 300, "excalibur");

        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> jeu.recompenses.recuperer("p1", "bizarre")));
        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> jeu.recompenses.recuperer("p1", "bizarre")));
        assertEquals(0, guerrier.getXp());
        assertTrue(jeu.butin.consulter("p1").isEmpty());
    }

    @Test void uneRencontreNePeutPasAvoirUneXpNegativeNiUnButinAbsent() {
        assertThrows(IllegalArgumentException.class, () -> new Rencontre("r", "R", -1, List.of()));
        assertTrue(new Rencontre("r", "R", 0, null).butin().isEmpty());
    }

    @Test void lesRecompensesSontJournalisees_xpNiveauEtButin() {
        Heros seul = jeu.heros(ClasseHeros.GUERRIER);
        jeu.partie("p2", seul);
        jeu.rencontreRemportee("p2", "troll", 300, "hache");

        jeu.recompenses.recuperer("p2", "troll");

        List<String> journal = jeu.messagesDuJournal("p2");
        assertEquals(4, journal.size());
        assertTrue(journal.get(0).contains("récompenses"));
        assertEquals(seul.getNom() + " gagne 300 XP", journal.get(1));
        assertEquals(seul.getNom() + " passe au niveau 2 (+8 PV max)", journal.get(2));
        assertEquals("Butin obtenu : Hache (à attribuer à un héros)", journal.get(3));
    }
}
