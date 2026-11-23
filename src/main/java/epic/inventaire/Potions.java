package epic.inventaire;

import epic.modele.Heros;
import epic.modele.HerosHorsCombatException;
import epic.modele.Objet;
import epic.modele.PotionSoin;
import epic.shared.Des;

public class Potions {
    public record ResultatPotion(int jet, int pvRendus, int pvActuels) {}

    private final Des des;

    public Potions(Des des) {
        this.des = des;
    }

    public ResultatPotion utiliserPotionSoin(Heros heros, String objetId) {
        PotionSoin potion = trouverPotion(heros, objetId);
        exigerHerosEnEtatDAgir(heros);
        int jet = potion.tirerSoin(des);
        int pvRendus = heros.soigner(jet);
        heros.retirerObjet(potion.id());
        return new ResultatPotion(jet, pvRendus, heros.getPvActuels());
    }

    private static PotionSoin trouverPotion(Heros heros, String objetId) {
        Objet objet = heros.trouverObjet(objetId);
        if (!(objet instanceof PotionSoin potion)) {
            throw new TypeObjetInvalideException(objet.nom(), "une potion de soin");
        }
        return potion;
    }

    private static void exigerHerosEnEtatDAgir(Heros heros) {
        if (heros.estHorsCombat()) {
            throw new HerosHorsCombatException(heros.getNom(), "utiliser de potion");
        }
    }
}
