package rpg.creature;

import java.util.Comparator;
import java.util.List;

public class CiblePVMinimum
        implements ComportementCreature {

    @Override
    public CibleCombat choisirCible(
            List<CibleCombat> cibles) {

        return cibles.stream()
                .filter(CibleCombat::estActive)
                .min(Comparator.comparingInt(
                        CibleCombat::getPointsDeVie))
                .orElse(null);
    }
}
