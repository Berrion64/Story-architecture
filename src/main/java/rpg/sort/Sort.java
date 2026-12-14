package rpg.sort;

import java.util.List;
import combat.domain.des.DesAleatoires;
import combat.domain.des.LanceurDeDes;

public abstract class Sort {
    private final String nom;
    private final int coutMagie;
    private final LanceurDeDes lanceurDeDes;

    protected Sort(String nom, int coutMagie) {
        this(nom, coutMagie, new DesAleatoires());
    }

    protected Sort(String nom, int coutMagie, LanceurDeDes lanceurDeDes) {
        if (nom == null || nom.isBlank() || coutMagie < 0 || lanceurDeDes == null) {
            throw new IllegalArgumentException("Sort invalide");
        }

        this.nom = nom;
        this.coutMagie = coutMagie;
        this.lanceurDeDes = lanceurDeDes;
    }

    protected int roll(int nb, int faces, int bonus) {
        return lanceurDeDes.roll(nb, faces, bonus);
    }

    public String getNom() {
        return nom;
    }

    public int getCoutMagie() {
        return coutMagie;
    }

    public final boolean lancer(
            LanceurSort lanceur,
            List<CibleSort> cibles) {

        if (lanceur == null || cibles == null) {
            return false;
        }

        if (!peutEtreLance(lanceur, cibles)) {
            return false;
        }

        if (!lanceur.depenserMagie(coutMagie)) {
            return false;
        }

        appliquerEffet(lanceur, cibles);
        return true;
    }

    protected abstract boolean peutEtreLance(
            LanceurSort lanceur,
            List<CibleSort> cibles);

    protected abstract void appliquerEffet(
            LanceurSort lanceur,
            List<CibleSort> cibles);
}
