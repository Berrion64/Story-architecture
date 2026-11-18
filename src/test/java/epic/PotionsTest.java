package epic;

import epic.domaineE.Inventaire;
import epic.domaineE.Potions;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.Des;
import epic.shared.ErreurJeu;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PotionsTest {
    @AfterEach void reset() { Des.reinitialiser(); }

    @Test void potion_2d4plus2_disparaitApresUsage() {
        Heros h = HerosMock.creer();
        h.setPvActuels(1); h.setPvMax(20);
        Objet p = Inventaire.ajouterObjetParCle(h, "potion_soin");
        Des.forcer(3, 4);                       // 3 + 4 + 2 = 9
        var r = Potions.utiliserPotionSoin(h, p.id());
        assertEquals(9, r.jet());
        assertEquals(10, h.getPvActuels());
        assertEquals(0, h.getInventaire().size());
    }

    @Test void potionPlafonneeAuxPvMax() {
        Heros h = HerosMock.creer();
        h.setPvActuels(11); h.setPvMax(12);
        Objet p = Inventaire.ajouterObjetParCle(h, "potion_soin");
        Des.forcer(4, 4);
        var r = Potions.utiliserPotionSoin(h, p.id());
        assertEquals(12, h.getPvActuels());
        assertEquals(1, r.soigne());
    }

    @Test void nonPotionRefusee() {
        Heros h = HerosMock.creer();
        Objet d = Inventaire.ajouterObjetParCle(h, "dague");
        var e = assertThrows(ErreurJeu.class, () -> Potions.utiliserPotionSoin(h, d.id()));
        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, e.getCode());
    }
}
