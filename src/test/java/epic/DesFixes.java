package epic;

import epic.domain.des.Des;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

final class DesFixes implements Des {
    private final Deque<Integer> valeurs = new ArrayDeque<>();

    DesFixes(int... valeursImposees) {
        for (int valeur : valeursImposees) {
            valeurs.add(valeur);
        }
    }

    @Override
    public ResultatDe roll(int nb, int faces, int bonus) {
        List<Integer> jets = new ArrayList<>();
        int total = bonus;
        for (int i = 0; i < nb; i++) {
            Integer jet = valeurs.poll();
            if (jet == null) {
                throw new IllegalStateException("Aucun jet imposé pour ce dé : le test ne prévoyait pas ce lancer");
            }
            jets.add(jet);
            total += jet;
        }
        return new ResultatDe(total, jets, bonus);
    }
}
