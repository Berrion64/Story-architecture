package rpg.creature;

import java.util.Comparator;
import java.util.List;

public class CiblePVMaximum
        implements ComportementCreature {

    @Override
    public CibleCombat choisirCible(
            List<CibleCombat> cibles) {

        return cibles.stream()
                .filter(CibleCombat::estActive)
                .max(Comparator.comparingInt(
                        CibleCombat::getPointsDeVie))
                .orElse(null);
    }
}
