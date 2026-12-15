package rpg.sort;

import java.util.List;
import combat.domain.des.LanceurDeDes;
import rpg.effet.DefenseRenforcee;

public class Benediction extends Sort {

    public Benediction() {
        super("Bénédiction", 4);
    }

    public Benediction(LanceurDeDes lanceurDeDes) {
        super("Bénédiction", 4, lanceurDeDes);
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
            cible.ajouterEffet(new DefenseRenforcee(1, 1));
        }
    }
}
