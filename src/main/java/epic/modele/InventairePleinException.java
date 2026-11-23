package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class InventairePleinException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public InventairePleinException(int capacite) {
        super(CodeErreur.INVENTAIRE_PLEIN, "Inventaire plein (maximum " + capacite + " objets)");
    }
}
