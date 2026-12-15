package epic.application.combat;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public final class ActionCombatInterditeException extends ErreurJeu {

    public ActionCombatInterditeException(String message) {
        super(CodeErreur.ACTION_INTERDITE_EN_COMBAT, message);
    }
}