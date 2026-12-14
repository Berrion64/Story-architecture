package rpg.creature;

import java.util.List;

public class DemoCreatures {

    static class HerosDemo implements CibleCombat {
        private final String nom;
        private final int pv;

        HerosDemo(String nom, int pv) {
            this.nom = nom;
            this.pv = pv;
        }

        @Override
        public String getNom() {
            return nom;
        }

        @Override
        public int getPointsDeVie() {
            return pv;
        }

        @Override
        public boolean estActive() {
            return pv > 0;
        }
    }

    public static void main(String[] args) {
        Creature gobelin = new Gobelin();
        Creature orc = new Orc();
        Creature troll = new Troll();

        List<CibleCombat> heros = List.of(
                new HerosDemo("Aria", 8),
                new HerosDemo("Thorin", 20),
                new HerosDemo("Eldrin", 0)
        );

        afficherCreature(gobelin, heros);
        afficherCreature(orc, heros);
        afficherCreature(troll, heros);
    }

    private static void afficherCreature(
            Creature creature,
            List<CibleCombat> heros) {

        System.out.println("\n--- " + creature.getNom() + " ---");
        System.out.println("PV : "
                + creature.getPointsDeVie()
                + "/" + creature.getPointsDeVieMax());
        System.out.println("CA : "
                + creature.getClasseArmure());
        System.out.println("Initiative : "
                + creature.getBonusInitiative());
        System.out.println("XP : "
                + creature.getExperience());
        System.out.println("Attaque : "
                + creature.getAttaque().getNom());
        System.out.println("Bonus attaque : +"
                + creature.getAttaque().getBonusAttaque());
        System.out.println("Dégâts : "
                + creature.getAttaque().getDescriptionDegats());

        CibleCombat cible = creature.choisirCible(heros);

        if (cible == null) {
            System.out.println("Aucune cible disponible.");
        } else {
            System.out.println("Cible choisie : "
                    + cible.getNom()
                    + " (" + cible.getPointsDeVie()
                    + " PV)");
        }
    }
}
