package epic;

import epic.domain.erreur.CodeErreur;
import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.Heros;
import epic.domain.heros.Objet;
import epic.domain.heros.Potions;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PotionsTest {
    private final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();

    private Objet donner(Heros heros, String cle) {
        Objet objet = catalogue.creer(cle);
        heros.ajouterObjet(objet);
        return objet;
    }

    private Heros heros(int pvActuels, int pvMax) {
        return HerosMock.guerrierAvecPv(pvActuels, pvMax);
    }

    @Test void potionDeSoin_2d4Plus2_lesPvAugmententDuSoinTire() {
        Heros heros = heros(1, 20);
        Objet potion = donner(heros, "potion_soin");

        Potions.ResultatPotion resultat = new Potions(new DesFixes(3, 4)).utiliserPotionSoin(heros, potion.id());

        assertEquals(9, resultat.jet());
        assertEquals(9, resultat.pvRendus());
        assertEquals(10, heros.getPvActuels());
    }

    @Test void potionDeSoin_valeursMinimaleEtMaximale() {
        Heros minimum = heros(1, 20);
        Heros maximum = heros(1, 20);

        int soinMinimal = new Potions(new DesFixes(1, 1))
                .utiliserPotionSoin(minimum, donner(minimum, "potion_soin").id()).jet();
        int soinMaximal = new Potions(new DesFixes(4, 4))
                .utiliserPotionSoin(maximum, donner(maximum, "potion_soin").id()).jet();

        assertEquals(4, soinMinimal);
        assertEquals(10, soinMaximal);
    }

    @Test void leSoinNeDepasseJamaisLesPvMax() {
        Heros heros = heros(11, 12);
        Objet potion = donner(heros, "potion_soin");

        Potions.ResultatPotion resultat = new Potions(new DesFixes(4, 4)).utiliserPotionSoin(heros, potion.id());

        assertEquals(12, heros.getPvActuels());
        assertEquals(1, resultat.pvRendus());
        assertEquals(10, resultat.jet());
    }

    @Test void laPotionDisparaitDeLInventaireApresUsage() {
        Heros heros = heros(5, 20);
        Objet potion = donner(heros, "potion_soin");

        new Potions(new DesFixes(2, 2)).utiliserPotionSoin(heros, potion.id());

        assertEquals(0, heros.nombreObjets());
        assertEquals(CodeErreur.OBJET_INTROUVABLE,
                Erreurs.codeDe(() -> new Potions(new DesFixes(2, 2)).utiliserPotionSoin(heros, potion.id())));
    }

    @Test void unHerosHorsCombat_aZeroPv_nePeutPasUtiliserDePotion() {
        Heros heros = heros(0, 20);
        Objet potion = donner(heros, "potion_soin");

        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, potion.id()));

        assertEquals(CodeErreur.HEROS_HORS_COMBAT, code);
        assertEquals(0, heros.getPvActuels());
        assertEquals(1, heros.nombreObjets());
    }

    @Test void unObjetQuiNEstPasUnePotion_estRefuseEtResteDansLInventaire() {
        Heros heros = heros(5, 20);
        Objet dague = donner(heros, "dague");

        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, dague.id()));

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, code);
        assertTrue(heros.objets().contains(dague));
    }

    @Test void unObjetAbsent_estIntrouvable() {
        Heros heros = heros(5, 20);

        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, "inconnu"));

        assertEquals(CodeErreur.OBJET_INTROUVABLE, code);
    }
}
