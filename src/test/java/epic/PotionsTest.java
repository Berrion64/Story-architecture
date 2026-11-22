package epic;

import epic.inventaire.CatalogueMemoire;
import epic.inventaire.CatalogueObjets;
import epic.inventaire.Potions;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PotionsTest {
    private final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();

    private Objet donner(Heros heros, String cle) {
        Objet objet = catalogue.creer(cle);
        heros.getInventaire().ajouter(objet);
        return objet;
    }

    private Heros heros(int pvActuels, int pvMax) {
        Heros heros = HerosMock.guerrier();
        heros.setPvMax(pvMax);
        heros.setPvActuels(pvActuels);
        return heros;
    }

    @Test void potionDeSoin_2d4Plus2_lesPvAugmententDuSoinTire() {
        Heros heros = heros(1, 20);
        Objet potion = donner(heros, "potion_soin");

        Potions.ResultatPotion resultat = new Potions(new DesFixes(3, 4)).utiliserPotionSoin(heros, potion.id());

        assertEquals(9, resultat.jet());                                    // 3 + 4 + 2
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

        assertEquals(0, heros.getInventaire().taille());
        assertEquals(CodeErreur.OBJET_INTROUVABLE,
                Erreurs.codeDe(() -> new Potions(new DesFixes(2, 2)).utiliserPotionSoin(heros, potion.id())));
    }

    @Test void unHerosHorsCombat_aZeroPv_nePeutPasUtiliserDePotion() {
        Heros heros = heros(0, 20);
        Objet potion = donner(heros, "potion_soin");

        // DesFixes sans valeur : si la potion lançait les dés malgré le refus, le test échouerait.
        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, potion.id()));

        assertEquals(CodeErreur.HEROS_HORS_COMBAT, code);
        assertEquals(0, heros.getPvActuels());
        assertEquals(1, heros.getInventaire().taille());
    }

    @Test void unObjetQuiNEstPasUnePotion_estRefuseEtResteDansLInventaire() {
        Heros heros = heros(5, 20);
        Objet dague = donner(heros, "dague");

        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, dague.id()));

        assertEquals(CodeErreur.TYPE_OBJET_INVALIDE, code);
        assertTrue(heros.getInventaire().objets().contains(dague));
    }

    @Test void unObjetAbsent_estIntrouvable() {
        Heros heros = heros(5, 20);

        CodeErreur code = Erreurs.codeDe(() -> new Potions(new DesFixes()).utiliserPotionSoin(heros, "inconnu"));

        assertEquals(CodeErreur.OBJET_INTROUVABLE, code);
    }
}
