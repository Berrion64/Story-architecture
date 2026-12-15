package epic;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import epic.domain.hero.ability.Ability;
import epic.domain.heros.CatalogueObjets;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.heros.Equipement;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.Objet;
import epic.domain.heros.RestrictionsClasse;
import epic.infrastructure.CatalogueMemoire;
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

    private Objet donner(Hero heros, String cle) {
        Objet objet = catalogue.creer(cle);
        heros.ajouterObjet(objet);
        return objet;
    }

    private Set<String> equipementsUtilisablesPar(HeroClass classe) {
        Hero heros = HeroMock.creer(classe);
        Set<String> utilisables = new TreeSet<>();
        for (String cle : TOUS_LES_EQUIPEMENTS) {
            Objet objet = donner(heros, cle);
            if (peutEquiper(heros, objet)) {
                utilisables.add(cle);
            }
        }
        return utilisables;
    }

    private boolean peutEquiper(Hero heros, Objet objet) {
        try {
            equipement.equiper(heros, objet.id());
            return true;
        } catch (ErreurJeu erreur) {
            assertEquals(CodeErreur.EQUIPEMENT_INCOMPATIBLE, erreur.getCode());
            return false;
        }
    }

    @Test void guerrier_armesDeMeleeEtArmuresLegeresEtLourdes() {
        assertEquals(Set.of("epee_longue", "hache", "masse", "dague", "baton", "armure_cuir", "armure_mailles"),
                equipementsUtilisablesPar(HeroClass.WARRIOR));
    }

    @Test void rodeur_arcsDaguesEpeesEtArmuresLegeres() {
        assertEquals(Set.of("arc", "dague", "epee_longue", "armure_cuir"),
                equipementsUtilisablesPar(HeroClass.RANGER));
    }

    @Test void mage_baton_dagueEtAucuneArmure() {
        assertEquals(Set.of("baton", "dague"), equipementsUtilisablesPar(HeroClass.MAGE));
    }

    @Test void clerc_massesBatonsEtArmuresLegeresEtLourdes() {
        assertEquals(Set.of("masse", "baton", "armure_cuir", "armure_mailles"),
                equipementsUtilisablesPar(HeroClass.CLERIC));
    }

    @Test void equipementIncompatible_estRefuse_etLEquipementActuelNeChangePas() {
        Hero mage = HeroMock.creer(HeroClass.MAGE);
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

    @Test void changerDArme_remplaceLArmePrecedente() {
        Hero guerrier = HeroMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");
        Objet hache = donner(guerrier, "hache");

        equipement.equiperArme(guerrier, epee.id());
        equipement.equiperArme(guerrier, hache.id());

        assertEquals(hache.id(), equipement.getArmeEquipee(guerrier).orElseThrow().id());
    }

    @Test void changerDArmure_remplaceLArmurePrecedente() {
        Hero guerrier = HeroMock.guerrier();
        Objet cuir = donner(guerrier, "armure_cuir");
        Objet mailles = donner(guerrier, "armure_mailles");

        equipement.equiperArmure(guerrier, cuir.id());
        equipement.equiperArmure(guerrier, mailles.id());

        assertEquals(mailles.id(), equipement.getArmureEquipee(guerrier).orElseThrow().id());
    }

    @Test void equiperUnObjetAbsent_estRefuse() {
        Hero guerrier = HeroMock.guerrier();

        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> equipement.equiperArme(guerrier, "inconnu")));
    }

    @Test void equiperUneArmureCommeUneArme_estUneErreurDeType() {
        Hero guerrier = HeroMock.guerrier();
        Objet cuir = donner(guerrier, "armure_cuir");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, Erreurs.codeDe(() -> equipement.equiperArme(guerrier, cuir.id())));
    }

    @Test void equiperUneArmeCommeUneArmure_estUneErreurDeType() {
        Hero guerrier = HeroMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE,
                Erreurs.codeDe(() -> equipement.equiperArmure(guerrier, epee.id())));
    }

    @Test void uneInstanceDePotionNEstPasEquipable() {
        Hero guerrier = HeroMock.guerrier();
        Objet potion = donner(guerrier, "potion_soin");

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, Erreurs.codeDe(() -> equipement.equiper(guerrier, potion.id())));
    }

    @Test void equiperSelonLaNature_placeLArmeOuLArmureAuBonEndroit() {
        Hero guerrier = HeroMock.guerrier();
        Objet epee = donner(guerrier, "epee_longue");
        Objet cuir = donner(guerrier, "armure_cuir");

        equipement.equiper(guerrier, epee.id());
        equipement.equiper(guerrier, cuir.id());

        assertEquals(epee.id(), equipement.getArmeEquipee(guerrier).orElseThrow().id());
        assertEquals(cuir.id(), equipement.getArmureEquipee(guerrier).orElseThrow().id());
    }

    private Hero guerrierAvecDexterite(int dexterite) {
        return HeroMock.avecCaracteristique(HeroClass.WARRIOR, Ability.DEXTERITY, dexterite);
    }

    @Test void caSansArmure_10PlusModificateurDeDexterite() {
        assertEquals(11, equipement.getCABase(guerrierAvecDexterite(12)));
        assertEquals(14, equipement.getCABase(guerrierAvecDexterite(18)));
        assertEquals(9, equipement.getCABase(guerrierAvecDexterite(8)));
    }

    @Test void caArmureDeCuir_11PlusModificateurDeDexterite() {
        Hero guerrier = guerrierAvecDexterite(14);
        equipement.equiperArmure(guerrier, donner(guerrier, "armure_cuir").id());

        assertEquals(13, equipement.getCABase(guerrier));
    }

    @Test void caArmureDeMailles_16SansBonusDeDexterite() {
        Hero dexterite18 = guerrierAvecDexterite(18);
        equipement.equiperArmure(dexterite18, donner(dexterite18, "armure_mailles").id());
        Hero dexterite8 = guerrierAvecDexterite(8);
        equipement.equiperArmure(dexterite8, donner(dexterite8, "armure_mailles").id());

        assertEquals(16, equipement.getCABase(dexterite18));
        assertEquals(16, equipement.getCABase(dexterite8));
    }

    @Test void retirerLArmureRedonneLaCASansArmure() {
        Hero guerrier = guerrierAvecDexterite(12);
        Objet mailles = donner(guerrier, "armure_mailles");
        equipement.equiperArmure(guerrier, mailles.id());

        guerrier.retirerObjet(mailles.id());

        assertEquals(11, equipement.getCABase(guerrier));
    }
}
