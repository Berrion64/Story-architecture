package rpg.effet;

public class DefenseRenforcee extends EffetTemporaire {
    private final int bonusCA;

    public DefenseRenforcee(int bonusCA, int dureeTours) {
        super(dureeTours);

        if (bonusCA < 0) {
            throw new IllegalArgumentException(
                    "Le bonus de CA ne peut pas être négatif");
        }

        this.bonusCA = bonusCA;
    }

    @Override
    public int modifierCA() {
        return bonusCA;
    }
}
