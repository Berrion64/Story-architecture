package rpg.effet;

import rpg.sort.CibleSort;
import combat.domain.des.DesAleatoires;
import combat.domain.des.LanceurDeDes;

public class Empoisonne extends EffetTemporaire {
    private final LanceurDeDes lanceurDeDes;

    public Empoisonne(int dureeTours) {
        this(dureeTours, new DesAleatoires());
    }

    public Empoisonne(int dureeTours, LanceurDeDes lanceurDeDes) {
        super(dureeTours);
        if (lanceurDeDes == null) throw new IllegalArgumentException("Le lanceur de dés est obligatoire.");
        this.lanceurDeDes = lanceurDeDes;
    }

    @Override
    public void auDebutTour(CibleSort cible) {
        if (cible == null || !cible.estActive()) {
            return;
        }

        int degats = lanceurDeDes.roll(1, 4, 0);
        cible.recevoirDegats(Math.max(0, degats));
    }
}
