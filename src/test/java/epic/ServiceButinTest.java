package epic;

import epic.inventaire.ObjetVue;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Inventaire;
import epic.recompenses.ButinEnAttente;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Attribution du butin par les joueurs (§15 du PDF) : « l'objet est alors ajouté à l'inventaire du héros ». */
class ServiceButinTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private Heros guerrier;
    private Heros clerc;
    private ButinEnAttente potion;

    @BeforeEach void recupererUneRencontreAvecUnePotion() {
        guerrier = jeu.heros(ClasseHeros.GUERRIER);
        clerc = jeu.heros(ClasseHeros.CLERC);
        jeu.partie("p1", guerrier, clerc);
        jeu.rencontreRemportee("p1", "r1", 100, "potion_soin");
        jeu.recompenses.recuperer("p1", "r1");
        potion = jeu.butin.consulter("p1").get(0);
    }

    private void remplirInventaire(Heros heros) {
        for (int i = 0; i < Inventaire.CAPACITE_MAX; i++) {
            jeu.donner(heros, "dague");
        }
    }

    @Test void lObjetEstAjouteALInventaireDuHerosChoisi_etNEstPlusEnAttente() {
        ObjetVue vue = jeu.butin.attribuer("p1", potion.id(), clerc.getId());

        assertEquals("Potion de soin", vue.nom());
        assertEquals(1, clerc.getInventaire().taille());
        assertEquals(0, guerrier.getInventaire().taille());
        assertTrue(jeu.butin.consulter("p1").isEmpty());
    }

    @Test void lAttributionEstJournalisee() {
        jeu.butin.attribuer("p1", potion.id(), clerc.getId());

        String dernier = jeu.messagesDuJournal("p1").get(jeu.messagesDuJournal("p1").size() - 1);
        assertEquals(clerc.getNom() + " reçoit Potion de soin", dernier);
    }

    @Test void inventairePlein_laisseLObjetEnAttente_puisUnAutreHerosPeutLeRecevoir() {
        remplirInventaire(guerrier);

        CodeErreur code = Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), guerrier.getId()));

        assertEquals(CodeErreur.INVENTAIRE_PLEIN, code);
        assertEquals(10, guerrier.getInventaire().taille());
        assertEquals(1, jeu.butin.consulter("p1").size());

        jeu.butin.attribuer("p1", potion.id(), clerc.getId());
        assertEquals(1, clerc.getInventaire().taille());
    }

    @Test void unObjetNePeutEtreAttribueQuUneSeuleFois() {
        jeu.butin.attribuer("p1", potion.id(), clerc.getId());

        CodeErreur code = Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), guerrier.getId()));

        assertEquals(CodeErreur.BUTIN_INTROUVABLE, code);
        assertEquals(0, guerrier.getInventaire().taille());
    }

    @Test void unButinInconnu_estIntrouvable() {
        assertEquals(CodeErreur.BUTIN_INTROUVABLE, Erreurs.codeDe(() -> jeu.butin.attribuer("p1", "inconnu", clerc.getId())));
    }

    @Test void lObjetNePeutEtreDonneQuAUnHerosDuGroupe() {
        Heros etranger = jeu.heros(ClasseHeros.RODEUR);

        CodeErreur code = Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), etranger.getId()));

        assertEquals(CodeErreur.HEROS_HORS_GROUPE, code);
        assertEquals(0, etranger.getInventaire().taille());
        assertEquals(1, jeu.butin.consulter("p1").size());
    }

    @Test void unHerosInconnu_estIntrouvable() {
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), "inconnu")));
    }

    @Test void leHerosChoisiEstObligatoire() {
        assertEquals(CodeErreur.PARAMETRE_INVALIDE, Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), null)));
        assertEquals(CodeErreur.PARAMETRE_INVALIDE, Erreurs.codeDe(() -> jeu.butin.attribuer("p1", potion.id(), "  ")));
    }

    @Test void unObjetAttribueEstUnObjetNormalDeLInventaire() {
        jeu.butin.attribuer("p1", potion.id(), clerc.getId());

        assertEquals("potion_soin", clerc.getInventaire().objets().get(0).cle());
    }

    @Test void consulterLeButinDUnePartieInconnue_estIntrouvable() {
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.butin.consulter("inconnue")));
        assertEquals(CodeErreur.PARTIE_INTROUVABLE, Erreurs.codeDe(() -> jeu.butin.attribuer("inconnue", "x", "y")));
    }
}
