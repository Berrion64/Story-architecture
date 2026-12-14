package epic;

import epic.application.inventaire.InventaireOutput;
import epic.application.inventaire.ObjetOutput;
import epic.application.inventaire.PotionOutput;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.Objet;
import epic.domain.partie.Partie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CasInventaireTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private CasInventaire service;
    private Hero guerrier;
    private Partie partie;

    @BeforeEach void preparer() {
        service = jeu.inventaire(new DesFixes(3, 4));
        guerrier = jeu.hero(HeroClass.WARRIOR);
        partie = jeu.partie("p1", guerrier);
    }

    @Test void consulterLInventaire_listeLesObjetsLaCapaciteEtLEquipement() {
        Objet epee = jeu.donner(guerrier, "epee_longue");
        jeu.donner(guerrier, "potion_soin");
        service.equiper(guerrier.getId().toString(), epee.id());

        InventaireOutput vue = service.consulter(guerrier.getId().toString());

        assertEquals(2, vue.taille());
        assertEquals(10, vue.capaciteMax());
        assertEquals(epee.id(), vue.armeEquipeeId());
        assertNull(vue.armureEquipeeId());
        assertEquals("ARME", vue.objets().get(0).type());
        assertEquals("Épée longue", vue.objets().get(0).nom());
    }

    @Test void equiperHorsCombat_changeLArmeEtLEstJournalise() {
        Objet hache = jeu.donner(guerrier, "hache");

        ObjetOutput vue = service.equiper(guerrier.getId().toString(), hache.id());

        assertEquals("Hache", vue.nom());
        assertEquals(hache.id(), guerrier.armeEquipee().orElseThrow().id());
        assertEquals(guerrier.getName().value() + " équipe Hache", jeu.messagesDuJournal("p1").get(0));
    }

    @Test void utiliserUnePotionHorsCombat_soigneEtEstJournalise() {
        Objet potion = jeu.donner(guerrier, "potion_soin");
        HeroMock.blesser(guerrier, 2);

        PotionOutput resultat = service.utiliserPotion(guerrier.getId().toString(), potion.id());

        assertEquals(9, resultat.pvRendus());
        assertEquals(11, guerrier.getHitPoints().current());
        assertTrue(jeu.messagesDuJournal("p1").get(0).contains("9 PV"));
    }

    @Test void jeterUnObjetHorsCombat_leRetireEtLeJournalise() {
        Objet dague = jeu.donner(guerrier, "dague");

        service.jeter(guerrier.getId().toString(), dague.id());

        assertEquals(0, guerrier.nombreObjets());
        assertEquals(guerrier.getName().value() + " jette Dague", jeu.messagesDuJournal("p1").get(0));
    }

    @Test void pendantUnCombat_changerDEquipementEstRefuse_etRienNeChange() {
        Objet hache = jeu.donner(guerrier, "hache");
        partie.demarrerCombat("combat-1");

        CodeErreur code = Erreurs.codeDe(() -> service.equiper(guerrier.getId().toString(), hache.id()));

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, code);
        assertTrue(guerrier.armeEquipee().isEmpty());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void pendantUnCombat_utiliserUnePotionParLApiEstRefuse_laPotionResteDisponible() {
        Objet potion = jeu.donner(guerrier, "potion_soin");
        HeroMock.blesser(guerrier, 2);
        partie.demarrerCombat("combat-1");

        CodeErreur code = Erreurs.codeDe(() -> service.utiliserPotion(guerrier.getId().toString(), potion.id()));

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, code);
        assertEquals(2, guerrier.getHitPoints().current());
        assertEquals(1, guerrier.nombreObjets());
    }

    @Test void pendantUnCombat_jeterUnObjetEstRefuse() {
        Objet dague = jeu.donner(guerrier, "dague");
        partie.demarrerCombat("combat-1");

        String guerrierId = guerrier.getId().toString();

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, Erreurs.codeDe(() -> service.jeter(guerrierId, dague.id())));
        assertEquals(1, guerrier.nombreObjets());
    }

    @Test void consulterLInventairePendantUnCombatResteAutorise() {
        partie.demarrerCombat("combat-1");

        assertEquals(0, service.consulter(guerrier.getId().toString()).taille());
    }

    @Test void lesActionsRedeviennentPossiblesQuandLeCombatEstTermine() {
        Objet hache = jeu.donner(guerrier, "hache");
        partie.demarrerCombat("combat-1");
        partie.terminerCombat();

        service.equiper(guerrier.getId().toString(), hache.id());

        assertEquals(hache.id(), guerrier.armeEquipee().orElseThrow().id());
    }

    @Test void unHerosQuiNEstDansAucunePartie_peutEquiperSansJournal() {
        Hero solitaire = jeu.hero(HeroClass.WARRIOR);
        Objet hache = jeu.donner(solitaire, "hache");

        service.equiper(solitaire.getId().toString(), hache.id());

        assertEquals(hache.id(), solitaire.armeEquipee().orElseThrow().id());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void unHerosInconnu_estIntrouvable() {
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.consulter("inconnu")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.equiper("inconnu", "x")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.utiliserPotion("inconnu", "x")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.jeter("inconnu", "x")));
    }

    @Test void unEquipementIncompatibleEstRefuseParLApi() {
        Hero mage = jeu.hero(HeroClass.MAGE);
        Objet epee = jeu.donner(mage, "epee_longue");

        String mageId = mage.getId().toString();

        assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE, Erreurs.codeDe(() -> service.equiper(mageId, epee.id())));
    }
}
