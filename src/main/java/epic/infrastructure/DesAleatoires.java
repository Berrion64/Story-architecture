package epic.infrastructure;

import epic.domain.des.Des;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DesAleatoires implements Des {
    private final Random hasard;

    public DesAleatoires() { this(new Random()); }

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
