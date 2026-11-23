package epic.recompenses;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class ButinIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ButinIntrouvableException(String butinId) {
        super(CodeErreur.BUTIN_INTROUVABLE, "Butin " + butinId + " introuvable ou déjà attribué");
    }
}
