package combat.test;

import combat.domain.LanceurDeDes;

public class LanceurDeDesTest implements LanceurDeDes {

    private final int[] resultats;
    private int index = 0;

    public LanceurDeDesTest(int... resultats) {
        this.resultats = resultats;
    }

    @Override
    public int roll(int nb, int faces, int bonus) {
        if (nb < 1 || faces < 1) {
            throw new IllegalArgumentException("Dés invalides.");
        }
        if (index + nb > resultats.length) {
            throw new IllegalStateException("Il n'y a plus assez de résultats de test.");
        }
        int total = bonus;

        for (int i = 0; i < nb; i++) {
            int resultat = resultats[index++];

            if (resultat < 1 || resultat > faces) {
                throw new IllegalStateException("Résultat invalide pour un dé de " + faces + " faces.");
            }
            total += resultat;
        }

        return total;
    }
}
