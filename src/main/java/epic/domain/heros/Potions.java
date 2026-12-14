package epic.domain.heros;

import epic.domain.des.Des;
import epic.domain.hero.entity.Hero;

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

    public ResultatPotion utiliserPotionSoin(
            Hero hero,
            String objetId
    ) {
        PotionSoin potion = trouverPotion(hero, objetId);

        exigerHerosEnEtatDAgir(hero);

        int jet = potion.tirerSoin(des);
        int pvAvant = hero.getHitPoints().current();

        hero.heal(jet);

        int pvActuels = hero.getHitPoints().current();
        int pvRendus = pvActuels - pvAvant;

        hero.retirerObjet(potion.id());

        return new ResultatPotion(jet, pvRendus, pvActuels);
    }

    private static PotionSoin trouverPotion(
            Hero hero,
            String objetId
    ) {
        Objet objet = hero.trouverObjet(objetId);

        if (!(objet instanceof PotionSoin potion)) {
            throw new TypeObjetInvalideException(
                    objet.nom(),
                    "une potion de soin"
            );
        }

        return potion;
    }

    private static void exigerHerosEnEtatDAgir(Hero hero) {
        if (hero.isIncapacitated()) {
            throw new HerosHorsCombatException(
                    hero.getName().value(),
                    "utiliser de potion"
            );
        }
    }
}
