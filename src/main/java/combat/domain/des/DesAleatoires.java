package combat.domain.des;

import java.util.concurrent.ThreadLocalRandom;

public final class DesAleatoires implements LanceurDeDes {
    @Override
    public int roll(int nb, int faces, int bonus) {
        if (nb < 1 || faces < 2) throw new IllegalArgumentException("Paramètres de dés invalides.");
        int total = bonus;
        for (int i = 0; i < nb; i++) total += ThreadLocalRandom.current().nextInt(1, faces + 1);
        return total;
    }
}
