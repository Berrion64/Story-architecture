package epic;

import epic.domaineE.Catalogue;
import epic.domaineE.Equipement;
import epic.domaineE.Inventaire;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventaireTest {
    private static CodeErreur code(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ErreurJeu.class, e).getCode();
    }

    @Test void plafondInventaire_11eObjetRefuse() {
        Heros h = HerosMock.creer();
        for (int i = 0; i < Catalogue.MAX_INVENTAIRE; i++) Inventaire.ajouterObjetParCle(h, "dague");
        assertEquals(CodeErreur.INVENTAIRE_PLEIN, code(() -> Inventaire.ajouterObjetParCle(h, "dague")));
        assertEquals(10, h.getInventaire().size());
    }

    @Test void objetInconnuRefuse() {
        assertEquals(CodeErreur.OBJET_INTROUVABLE, code(() -> Inventaire.ajouterObjetParCle(HerosMock.creer(), "excalibur")));
    }

    @Test void restrictionParClasse_magicienSansEpeeNiMailles() {
        Heros h = HerosMock.creer(ClasseHeros.MAGICIEN);
        Objet epee = Inventaire.ajouterObjetParCle(h, "epee_longue");
        Objet mailles = Inventaire.ajouterObjetParCle(h, "cotte_mailles");
        assertEquals(CodeErreur.RESTRICTION_CLASSE, code(() -> Equipement.equiperArme(h, epee.id())));
        assertEquals(CodeErreur.RESTRICTION_CLASSE, code(() -> Equipement.equiperArmure(h, mailles.id())));
        assertNull(h.getArmeEquipeeId());
    }

    @Test void equiperEtChangerArme_mauvaisTypeRefuse() {
        Heros h = HerosMock.creer();
        Objet epee = Inventaire.ajouterObjetParCle(h, "epee_longue");
        Objet dague = Inventaire.ajouterObjetParCle(h, "dague");
        Objet cuir = Inventaire.ajouterObjetParCle(h, "armure_cuir");
        Equipement.equiperArme(h, epee.id());
        assertEquals(epee.id(), h.getArmeEquipeeId());
        Equipement.equiperArme(h, dague.id());
        assertEquals(dague.id(), h.getArmeEquipeeId());
        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, code(() -> Equipement.equiperArme(h, cuir.id())));
        Equipement.equiperArmure(h, cuir.id());
        assertEquals(11, Equipement.getCABase(h));
    }

    @Test void caBaseSansArmure_etRetraitDesequipe() {
        Heros h = HerosMock.creer();
        assertEquals(10, Equipement.getCABase(h));
        Objet epee = Inventaire.ajouterObjetParCle(h, "epee_longue");
        Equipement.equiperArme(h, epee.id());
        Inventaire.retirerObjet(h, epee.id());
        assertNull(h.getArmeEquipeeId());
        assertTrue(Equipement.getArmeEquipee(h).isEmpty());
    }
}
