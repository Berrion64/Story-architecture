package rpg.sort;

import java.util.List;
import combat.domain.des.LanceurDeDes;

public class BouleDeFeu extends Sort {

    public BouleDeFeu() {
        super("Boule de feu", 4);
    }

    public BouleDeFeu(LanceurDeDes lanceurDeDes) {
        super("Boule de feu", 4, lanceurDeDes);
    }

    @Override
    protected boolean peutEtreLance(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        return !cibles.isEmpty()
                && cibles.stream().allMatch(
                c -> c != null && c.estActive());
    }

    @Override
    protected void appliquerEffet(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        for (CibleSort cible : cibles) {
            int degats = Math.max(0, roll(2, 6, lanceur.getModificateurIntelligence()));

            cible.recevoirDegats(degats);
        }
    }
}
