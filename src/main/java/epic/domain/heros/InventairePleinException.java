package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class InventairePleinException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public InventairePleinException(int capacite) {
        super(CodeErreur.INVENTAIRE_PLEIN, "Inventaire plein (maximum " + capacite + " objets)");
    }
}
