package epic;

import epic.inventaire.CatalogueMemoire;
import epic.inventaire.CatalogueObjets;
import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Inventaire;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventaireTest {
    private final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();
    private final Inventaire inventaire = new Inventaire();

    private Objet ajouter(String cle) {
        Objet objet = catalogue.creer(cle);
        inventaire.ajouter(objet);
        return objet;
    }

    private void remplir() {
        for (int i = 0; i < Inventaire.CAPACITE_MAX; i++) {
            ajouter("dague");
        }
    }

    @Test void capaciteMaximale_dixObjetsAcceptes_leOnziemeEstRefuse() {
        remplir();

        assertTrue(inventaire.estPlein());
        assertEquals(CodeErreur.INVENTAIRE_PLEIN, Erreurs.codeDe(() -> inventaire.ajouter(catalogue.creer("dague"))));
        assertEquals(10, inventaire.taille());
    }

    @Test void chaqueExemplaireCompteCommeUnObjet_memeSiCesontDesPotionsIdentiques() {
        for (int i = 0; i < Inventaire.CAPACITE_MAX; i++) {
            ajouter("potion_soin");
        }

        assertEquals(CodeErreur.INVENTAIRE_PLEIN, Erreurs.codeDe(() -> ajouter("potion_soin")));
    }

    @Test void unObjetEquipeResteDansLInventaireEtCompteDansLaCapacite() {
        Arme epee = (Arme) ajouter("epee_longue");
        inventaire.equiperArme(epee);

        assertEquals(1, inventaire.taille());
        assertEquals(epee, inventaire.armeEquipee().orElseThrow());
    }

    @Test void retirerUnObjetLiberUnePlace() {
        remplir();
        Objet premier = inventaire.objets().get(0);

        inventaire.retirer(premier.id());

        assertFalse(inventaire.estPlein());
        ajouter("masse");
        assertEquals(10, inventaire.taille());
    }

    @Test void retirerUnObjetEquipeLeDesequipe() {
        Arme epee = (Arme) ajouter("epee_longue");
        Armure mailles = (Armure) ajouter("armure_mailles");
        inventaire.equiperArme(epee);
        inventaire.equiperArmure(mailles);

        inventaire.retirer(epee.id());
        inventaire.retirer(mailles.id());

        assertTrue(inventaire.armeEquipee().isEmpty());
        assertTrue(inventaire.armureEquipee().isEmpty());
        assertFalse(inventaire.estEquipe(epee.id()));
    }

    @Test void retirerUnAutreObjetNeDesequipePasLArmeEquipee() {
        Arme epee = (Arme) ajouter("epee_longue");
        Objet potion = ajouter("potion_soin");
        inventaire.equiperArme(epee);

        inventaire.retirer(potion.id());

        assertTrue(inventaire.estEquipe(epee.id()));
    }

    @Test void unObjetAbsentEstIntrouvable() {
        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> inventaire.trouver("inconnu")));
        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> inventaire.retirer("inconnu")));
    }

    @Test void onNePeutPasEquiperUnObjetQueLonNePossedePas() {
        Arme dagueNonPossedee = (Arme) catalogue.creer("dague");

        assertEquals(CodeErreur.OBJET_INTROUVABLE, Erreurs.codeDe(() -> inventaire.equiperArme(dagueNonPossedee)));
        assertTrue(inventaire.armeEquipee().isEmpty());
    }

    @Test void laListeExposeeNePermetPasDeContournerLaCapacite() {
        remplir();

        assertThrows(UnsupportedOperationException.class, () -> inventaire.objets().add(catalogue.creer("dague")));
    }
}
