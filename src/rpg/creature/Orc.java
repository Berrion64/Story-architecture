package rpg.creature;

public class Orc extends Creature {

    public Orc() {
        super(
                "Orc",
                15,
                13,
                1,
                100,
                new Attaque("Hache", 4, 1, 8, 2),
                new CiblePVMaximum()
        );
    }
}
