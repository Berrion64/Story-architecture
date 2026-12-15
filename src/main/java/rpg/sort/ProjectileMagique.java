package rpg.sort;

import java.util.List;
import combat.domain.des.LanceurDeDes;

public class ProjectileMagique extends Sort {

    public ProjectileMagique() {
        super("Projectile magique", 2);
    }

    public ProjectileMagique(LanceurDeDes lanceurDeDes) {
        super("Projectile magique", 2, lanceurDeDes);
    }

    @Override
    protected boolean peutEtreLance(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        return cibles.size() == 1
                && cibles.get(0) != null
                && cibles.get(0).estActive();
    }

    @Override
    protected void appliquerEffet(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        int degats = Math.max(0, roll(1, 6, lanceur.getModificateurIntelligence()));

        cibles.get(0).recevoirDegats(degats);
    }
}
