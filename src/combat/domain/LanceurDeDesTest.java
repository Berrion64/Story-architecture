package combat.domain;

public class LanceurDeDesTest implements LanceurDeDes {

    private final int[] resultats;
    private int index = 0;

    public LanceurDeDesTest(int... resultats) {
        this.resultats = resultats;
    }

    @Override
    public int roll(int nb, int faces, int bonus) {
        if (index >= resultats.length) {
            throw new IllegalStateException("Il n'y a plus de résultats de test.");
        }

        return resultats[index++] + bonus;
    }
}
