package epic.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Dés réellement aléatoires (version de production du contrat {@link Des}). */
public class DesAleatoires implements Des {
    private final Random hasard;

    public DesAleatoires() { this(new Random()); }

    /** Permet d'imposer une graine pour obtenir des jets reproductibles. */
    public DesAleatoires(Random hasard) { this.hasard = hasard; }

    @Override
    public ResultatDe roll(int nb, int faces, int bonus) {
        List<Integer> jets = new ArrayList<>(nb);
        for (int i = 0; i < nb; i++) {
            jets.add(1 + hasard.nextInt(faces));
        }
        int total = bonus + jets.stream().mapToInt(Integer::intValue).sum();
        return new ResultatDe(total, List.copyOf(jets), bonus);
    }
}
