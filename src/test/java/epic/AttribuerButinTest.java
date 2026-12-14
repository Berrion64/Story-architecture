package epic;

import epic.application.inventaire.ObjetOutput;
import epic.application.recompense.ButinOutput;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.Inventaire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttribuerButinTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Hero guerrier;
    private Hero clerc;
    private ButinOutput potion;

    @BeforeEach void recupererUneRencontreAvecUnePotion() {
        guerrier = jeu.hero(HeroClass.WARRIOR);
        clerc = jeu.hero(HeroClass.CLERIC);
        jeu.partie("p1", guerrier, clerc);
        jeu.rencontreRemportee("p1", "r1", 100, "potion_soin");
        jeu.recuperer("p1", "r1");
        potion = jeu.consulterButin("p1").get(0);
    }

    private void remplirInventaire(Hero heros) {
        for (int i = 0; i < Inventaire.CAPACITE_MAX; i++) {
            jeu.donner(heros, "dague");
        }
    }

    @Test void lObjetEstAjouteALInventaireDuHerosChoisi_etNEstPlusEnAttente() {
        ObjetOutput vue = jeu.attribuer("p1", potion.id(), clerc.getId().toString());

        assertEquals("Potion de soin", vue.nom());
        assertEquals(1, clerc.nombreObjets());
        assertEquals(0, guerrier.nombreObjets());
        assertTrue(jeu.consulterButin("p1").isEmpty());
    }

    @Test void lAttributionEstJournalisee() {
        jeu.attribuer("p1", potion.id(), clerc.getId().toString());

        String dernier = jeu.messagesDuJournal("p1").get(jeu.messagesDuJournal("p1").size() - 1);
        assertEquals(clerc.getName().value() + " reçoit Potion de soin", dernier);
    }

    @Test void inventairePlein_laisseLObjetEnAttente_puisUnAutreHerosPeutLeRecevoir() {
        remplirInventaire(guerrier);

        CodeErreur code = Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), guerrier.getId().toString()));

        assertEquals(CodeErreur.INVENTAIRE_PLEIN, code);
        assertEquals(10, guerrier.nombreObjets());
        assertEquals(1, jeu.consulterButin("p1").size());

        jeu.attribuer("p1", potion.id(), clerc.getId().toString());
        assertEquals(1, clerc.nombreObjets());
    }

    @Test void unObjetNePeutEtreAttribueQuUneSeuleFois() {
        jeu.attribuer("p1", potion.id(), clerc.getId().toString());

        CodeErreur code = Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), guerrier.getId().toString()));

        assertEquals(CodeErreur.BUTIN_INTROUVABLE, code);
        assertEquals(0, guerrier.nombreObjets());
    }

    @Test void unButinInconnu_estIntrouvable() {
        String clercId = clerc.getId().toString();

        assertEquals(CodeErreur.BUTIN_INTROUVABLE, Erreurs.codeDe(() -> jeu.attribuer("p1", "inconnu", clercId)));
    }

    @Test void lObjetNePeutEtreDonneQuAUnHerosDuGroupe() {
        Hero etranger = jeu.hero(HeroClass.RANGER);

        CodeErreur code = Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), etranger.getId().toString()));

        assertEquals(CodeErreur.HEROS_HORS_GROUPE, code);
        assertEquals(0, etranger.nombreObjets());
        assertEquals(1, jeu.consulterButin("p1").size());
    }

    @Test void unHerosInconnu_estIntrouvable() {
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), "inconnu")));
    }

    @Test void leHerosChoisiEstObligatoire() {
        assertEquals(CodeErreur.PARAMETRE_INVALIDE, Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), null)));
        assertEquals(CodeErreur.PARAMETRE_INVALIDE, Erreurs.codeDe(() -> jeu.attribuer("p1", potion.id(), "  ")));
    }

    @Test void unObjetAttribueEstUnObjetNormalDeLInventaire() {
        jeu.attribuer("p1", potion.id(), clerc.getId().toString());

        assertEquals("potion_soin", clerc.objets().get(0).cle());
    }

    @Test void consulterLeButinDUnePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.consulterButin("inconnue")));
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.attribuer("inconnue", "x", "y")));
    }
}
