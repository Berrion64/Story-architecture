package epic;

import epic.inventaire.InventaireVue;
import epic.inventaire.ObjetVue;
import epic.inventaire.Potions;
import epic.inventaire.ServiceInventaire;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.TypeObjet;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cas d'utilisation exposés par l'API. Principe du §18 du PDF : en combat, changer d'arme et utiliser une potion
 * consomment l'action principale, donc le client ne peut pas les faire « gratuitement » par ces endpoints.
 */
class ServiceInventaireTest {
    private final ScenarioJeu jeu = new ScenarioJeu();
    private ServiceInventaire service;
    private Heros guerrier;
    private Partie partie;

    @BeforeEach void preparer() {
        service = jeu.serviceInventaire(new DesFixes(3, 4));
        guerrier = jeu.heros(ClasseHeros.GUERRIER);
        partie = jeu.partie("p1", guerrier);
    }

    @Test void consulterLInventaire_listeLesObjetsLaCapaciteEtLEquipement() {
        Objet epee = jeu.donner(guerrier, "epee_longue");
        jeu.donner(guerrier, "potion_soin");
        service.equiper(guerrier.getId(), epee.id());

        InventaireVue vue = service.consulter(guerrier.getId());

        assertEquals(2, vue.taille());
        assertEquals(10, vue.capaciteMax());
        assertEquals(epee.id(), vue.armeEquipeeId());
        assertNull(vue.armureEquipeeId());
        assertEquals(TypeObjet.ARME, vue.objets().get(0).type());
        assertEquals("Épée longue", vue.objets().get(0).nom());
    }

    @Test void equiperHorsCombat_changeLArmeEtLEstJournalise() {
        Objet hache = jeu.donner(guerrier, "hache");

        ObjetVue vue = service.equiper(guerrier.getId(), hache.id());

        assertEquals("Hache", vue.nom());
        assertEquals(hache.id(), guerrier.getInventaire().armeEquipee().orElseThrow().id());
        assertEquals(guerrier.getNom() + " équipe Hache", jeu.messagesDuJournal("p1").get(0));
    }

    @Test void utiliserUnePotionHorsCombat_soigneEtEstJournalise() {
        Objet potion = jeu.donner(guerrier, "potion_soin");
        guerrier.setPvActuels(2);

        Potions.ResultatPotion resultat = service.utiliserPotion(guerrier.getId(), potion.id());

        assertEquals(9, resultat.pvRendus());                               // 3 + 4 + 2
        assertEquals(11, guerrier.getPvActuels());
        assertTrue(jeu.messagesDuJournal("p1").get(0).contains("9 PV"));
    }

    @Test void jeterUnObjetHorsCombat_leRetireEtLeJournalise() {
        Objet dague = jeu.donner(guerrier, "dague");

        service.jeter(guerrier.getId(), dague.id());

        assertEquals(0, guerrier.getInventaire().taille());
        assertEquals(guerrier.getNom() + " jette Dague", jeu.messagesDuJournal("p1").get(0));
    }

    @Test void pendantUnCombat_changerDEquipementEstRefuse_etRienNeChange() {
        Objet hache = jeu.donner(guerrier, "hache");
        partie.setCombatActifId("combat-1");

        CodeErreur code = Erreurs.codeDe(() -> service.equiper(guerrier.getId(), hache.id()));

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, code);
        assertTrue(guerrier.getInventaire().armeEquipee().isEmpty());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void pendantUnCombat_utiliserUnePotionParLApiEstRefuse_laPotionResteDisponible() {
        Objet potion = jeu.donner(guerrier, "potion_soin");
        guerrier.setPvActuels(2);
        partie.setCombatActifId("combat-1");

        CodeErreur code = Erreurs.codeDe(() -> service.utiliserPotion(guerrier.getId(), potion.id()));

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, code);
        assertEquals(2, guerrier.getPvActuels());
        assertEquals(1, guerrier.getInventaire().taille());
    }

    @Test void pendantUnCombat_jeterUnObjetEstRefuse() {
        Objet dague = jeu.donner(guerrier, "dague");
        partie.setCombatActifId("combat-1");

        assertEquals(CodeErreur.ACTION_INTERDITE_EN_COMBAT, Erreurs.codeDe(() -> service.jeter(guerrier.getId(), dague.id())));
        assertEquals(1, guerrier.getInventaire().taille());
    }

    @Test void consulterLInventairePendantUnCombatResteAutorise() {
        partie.setCombatActifId("combat-1");

        assertEquals(0, service.consulter(guerrier.getId()).taille());
    }

    @Test void lesActionsRedeviennentPossiblesQuandLeCombatEstTermine() {
        Objet hache = jeu.donner(guerrier, "hache");
        partie.setCombatActifId("combat-1");
        partie.setCombatActifId(null);

        service.equiper(guerrier.getId(), hache.id());

        assertEquals(hache.id(), guerrier.getInventaire().armeEquipee().orElseThrow().id());
    }

    @Test void unHerosQuiNEstDansAucunePartie_peutEquiperSansJournal() {
        Heros solitaire = jeu.heros(ClasseHeros.GUERRIER);
        Objet hache = jeu.donner(solitaire, "hache");

        service.equiper(solitaire.getId(), hache.id());

        assertEquals(hache.id(), solitaire.getInventaire().armeEquipee().orElseThrow().id());
        assertTrue(jeu.messagesDuJournal("p1").isEmpty());
    }

    @Test void unHerosInconnu_estIntrouvable() {
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.consulter("inconnu")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.equiper("inconnu", "x")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.utiliserPotion("inconnu", "x")));
        assertEquals(CodeErreur.HEROS_INTROUVABLE, Erreurs.codeDe(() -> service.jeter("inconnu", "x")));
    }

    @Test void unEquipementIncompatibleEstRefuseParLApi() {
        Heros mage = jeu.heros(ClasseHeros.MAGE);
        Objet epee = jeu.donner(mage, "epee_longue");

        assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE, Erreurs.codeDe(() -> service.equiper(mage.getId(), epee.id())));
    }
}
