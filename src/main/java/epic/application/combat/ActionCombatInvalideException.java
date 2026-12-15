package epic.application.combat;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public final class ActionCombatInvalideException extends ErreurJeu {

    public ActionCombatInvalideException(String message) {
        super(CodeErreur.PARAMETRE_INVALIDE, message);
    }
}