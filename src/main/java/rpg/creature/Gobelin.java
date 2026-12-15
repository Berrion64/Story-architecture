package rpg.creature;

public class Gobelin extends Creature {

    public Gobelin() {
        super(
                "Gobelin",
                7,
                12,
                2,
                50,
                new Attaque("Dague rouillée", 3, 1, 6, 1),
                new CiblePVMinimum()
        );
    }
}
