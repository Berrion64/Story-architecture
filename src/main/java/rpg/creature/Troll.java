package rpg.creature;

public class Troll extends Creature {

    public Troll() {
        super(
                "Troll",
                35,
                15,
                0,
                300,
                new Attaque("Massue", 6, 2, 6, 3),
                new CibleAleatoire()
        );
    }
}
