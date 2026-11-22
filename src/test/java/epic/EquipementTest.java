package epic;

import epic.inventaire.CatalogueMemoire;
import epic.inventaire.CatalogueObjets;
import epic.inventaire.Equipement;
import epic.inventaire.RestrictionsClasse;
import epic.modele.Caracteristique;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipementTest {
    private static final List<String> TOUS_LES_EQUIPEMENTS = List.of(
            "epee_longue", "hache", "masse", "dague", "arc", "baton", "armure_cuir", "armure_mailles");

    private final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();
    private final Equipement equipement = new Equipement(RestrictionsClasse.parDefaut());

    private Objet donner(Heros heros, String cle) {
        Objet objet = catalogue.creer(cle);
        heros.getInventaire().ajouter(objet);
        return objet;
    }

    /** Essaie d'équiper chaque équipement du catalogue et retourne ceux que la classe peut réellement utiliser. */
    private Set<String> equipementsUtilisablesPar(ClasseHeros classe) {
        Heros heros = HerosMock.creer(classe);
        Set<String> utilisables = new TreeSet<>();
        for (String cle : TOUS_LES_EQUIPEMENTS) {
            Objet objet = donner(heros, cle);
            if (peutEquiper(heros, objet)) {
                utilisables.add(cle);
            }
        }
        return utilisables;
    }

    private boolean peutEquiper(Heros heros, Objet objet) {
        try {
            equipement.equiper(heros, objet.id());
            return true;
        } catch (ErreurJeu erreur) {
            assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE, erreur.getCode());
            return false;
        }
    }

    // ---- Restrictions d'équipement par classe (§5 du PDF) ----

    @Test void guerrier_armesDeMeleeEtArmuresLegeresEtLourdes() {
        assertEquals(Set.of("epee_longue", "hache", "masse", "dague", "baton", "armure_cuir", "armure_mailles"),
                equipementsUtilisablesPar(ClasseHeros.GUERRIER));
    }

    @Test void rodeur_arcsDaguesEpeesEtArmuresLegeres() {
        assertEquals(Set.of("arc", "dague", "epee_longue", "armure_cuir"),
                equipementsUtilisablesPar(ClasseHeros.RODEUR));
    }

    @Test void mage_baton_dagueEtAucuneArmure() {
        assertEquals(Set.of("baton", "dague"), equipementsUtilisablesPar(ClasseHeros.MAGE));
    }

    @Test void clerc_massesBatonsEtArmuresLegeresEtLourdes() {
        assertEquals(Set.of("masse", "baton", "armure_cuir", "armure_mailles"),
                equipementsUtilisablesPar(ClasseHeros.CLERC));
    }

    @Test void equipementIncompatible_estRefuse_etLEquipementActuelNeChangePas() {
        Heros mage = HerosMock.creer(ClasseHeros.MAGE);
        Objet baton = donner(mage, "baton");
        Objet epee = donner(mage, "epee_longue");
        Objet mailles = donner(mage, "armure_mailles");
        equipement.equiperArme(mage, baton.id());

        assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE, Erreurs.codeDe(() -> equipement.equiperArme(mage, epee.id())));
        assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE,
                Erreurs.codeDe(() -> equipement.equiperArmure(mage, mailles.id())));
        assertEquals(baton.id(), equipement.getArmeEquipee(mage).orElseThrow().id());
        assertTrue(equipement.getArmureEquipee(mage).isEmpty());
    }

    // ---- Équiper / changer d'arme et d'armure (§7 du PDF) ----

    @Test void changerDArme_remplaceLArmePrecedente() {
        Heros guerrier = HerosMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");
        Objet hache = donner(guerrier, "hache");

        equipement.equiperArme(guerrier, epee.id());
        equipement.equiperArme(guerrier, hache.id());

        assertEquals(hache.id(), equipement.getArmeEquipee(guerrier).orElseThrow().id());
    }

    @Test void changerDArmure_remplaceLArmurePrecedente() {
        Heros guerrier = HerosMock.guerrier();
        Objet cuir = donner(guerrier, "armure_cuir");
        Objet mailles = donner(guerrier, "armure_mailles");

        equipement.equiperArmure(guerrier, cuir.id());
        equipement.equiperArmure(guerrier, mailles.id());

        assertEquals(mailles.id(), equipement.getArmureEquipee(guerrier).orElseThrow().id());
    }

    @Test void equiperUnObjetAbsent_estRefuse() {
        Heros guerrier = HerosMock.guerrier();

        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> equipement.equiperArme(guerrier, "inconnu")));
    }

    @Test void equiperUneArmureCommeUneArme_estUneErreurDeType() {
        Heros guerrier = HerosMock.guerrier();
        Objet cuir = donner(guerrier, "armure_cuir");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, Erreurs.codeDe(() -> equipement.equiperArme(guerrier, cuir.id())));
    }

    @Test void equiperUneArmeCommeUneArmure_estUneErreurDeType() {
        Heros guerrier = HerosMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, Erreurs.codeDe(() -> equipement.equiperArmure(guerrier, epee.id())));
    }

    @Test void uneInstanceDePotionNEstPasEquipable() {
        Heros guerrier = HerosMock.guerrier();
        Objet potion = donner(guerrier, "potion_soin");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, Erreurs.codeDe(() -> equipement.equiper(guerrier, potion.id())));
    }

    @Test void equiperSelonLaNature_placeLArmeOuLArmureAuBonEndroit() {
        Heros guerrier = HerosMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");
        Objet cuir = donner(guerrier, "armure_cuir");

        equipement.equiper(guerrier, epee.id());
        equipement.equiper(guerrier, cuir.id());

        assertEquals(epee.id(), equipement.getArmeEquipee(guerrier).orElseThrow().id());
        assertEquals(cuir.id(), equipement.getArmureEquipee(guerrier).orElseThrow().id());
    }

    // ---- Classe d'armure (§7 du PDF) ----

    private Heros guerrierAvecDexterite(int dexterite) {
        Heros guerrier = HerosMock.guerrier();
        guerrier.getCaracteristiques().put(Caracteristique.DEXTERITE, dexterite);
        return guerrier;
    }

    @Test void caSansArmure_10PlusModificateurDeDexterite() {
        assertEquals(11, equipement.getCABase(guerrierAvecDexterite(12)));   // +1
        assertEquals(14, equipement.getCABase(guerrierAvecDexterite(18)));   // +4
        assertEquals(9, equipement.getCABase(guerrierAvecDexterite(8)));     // -1
    }

    @Test void caArmureDeCuir_11PlusModificateurDeDexterite() {
        Heros guerrier = guerrierAvecDexterite(14);                           // +2
        equipement.equiperArmure(guerrier, donner(guerrier, "armure_cuir").id());

        assertEquals(13, equipement.getCABase(guerrier));
    }

    @Test void caArmureDeMailles_16SansBonusDeDexterite() {
        Heros dexterite18 = guerrierAvecDexterite(18);                        // +4 ignoré
        equipement.equiperArmure(dexterite18, donner(dexterite18, "armure_mailles").id());
        Heros dexterite8 = guerrierAvecDexterite(8);                          // -1 ignoré
        equipement.equiperArmure(dexterite8, donner(dexterite8, "armure_mailles").id());

        assertEquals(16, equipement.getCABase(dexterite18));
        assertEquals(16, equipement.getCABase(dexterite8));
    }

    @Test void retirerLArmureRedonneLaCASansArmure() {
        Heros guerrier = guerrierAvecDexterite(12);
        Objet mailles = donner(guerrier, "armure_mailles");
        equipement.equiperArmure(guerrier, mailles.id());

        guerrier.getInventaire().retirer(mailles.id());

        assertEquals(11, equipement.getCABase(guerrier));
    }
}
