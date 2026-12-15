package rpg.creature;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class CibleAleatoire
        implements ComportementCreature {

    @Override
    public CibleCombat choisirCible(
            List<CibleCombat> cibles) {

        List<CibleCombat> actifs = cibles.stream()
                .filter(CibleCombat::estActive)
                .collect(Collectors.toList());

        if (actifs.isEmpty()) {
            return null;
        }

        int index = ThreadLocalRandom.current()
                .nextInt(actifs.size());

        return actifs.get(index);
    }
}
