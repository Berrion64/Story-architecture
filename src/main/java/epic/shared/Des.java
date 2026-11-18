package epic.shared;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Contrat : roll(nb, faces, bonus) -> ResultatDe.
 * ⚠ Module commun : la personne désignée écrit le vrai. Ceci est une version compatible
 * (avec mode "résultat forcé") pour que le domaine E fonctionne seul.
 */
public final class Des {
    public record ResultatDe(int total, List<Integer> jets, int bonus) {}

    private static final Random RNG = new Random();
    private static final Deque<Integer> FORCES = new ArrayDeque<>();

    private Des() {}

    public static void forcer(int... valeurs) { for (int v : valeurs) FORCES.add(v); }
    public static void reinitialiser() { FORCES.clear(); }

    public static ResultatDe roll(int nb, int faces, int bonus) {
        List<Integer> jets = new ArrayList<>();
        int somme = bonus;
        for (int i = 0; i < nb; i++) {
            int j = FORCES.isEmpty() ? 1 + RNG.nextInt(faces) : FORCES.poll();
            jets.add(j);
            somme += j;
        }
        return new ResultatDe(somme, jets, bonus);
    }
}
