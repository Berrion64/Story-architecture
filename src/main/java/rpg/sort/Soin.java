package rpg.sort;

import java.util.List;
import combat.domain.des.LanceurDeDes;

public class Soin extends Sort {

    public Soin() {
        super("Soin", 3);
    }

    public Soin(LanceurDeDes lanceurDeDes) {
        super("Soin", 3, lanceurDeDes);
    }

    @Override
    protected boolean peutEtreLance(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        return cibles.size() == 1
                && cibles.get(0) != null
                && cibles.get(0).getPointsDeVie()
                < cibles.get(0).getPointsDeVieMax();
    }

    @Override
    protected void appliquerEffet(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        int soin = Math.max(0, roll(1, 8, lanceur.getModificateurSagesse()));

        cibles.get(0).recevoirSoins(soin);
    }
}
