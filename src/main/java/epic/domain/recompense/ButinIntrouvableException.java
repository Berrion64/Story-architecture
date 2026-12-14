package epic.domain.recompense;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class ButinIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ButinIntrouvableException(String butinId) {
        super(CodeErreur.BUTIN_INTROUVABLE, "Butin " + butinId + " introuvable ou déjà attribué");
    }
}
