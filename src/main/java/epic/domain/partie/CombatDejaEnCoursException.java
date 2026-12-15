package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class CombatDejaEnCoursException extends ErreurJeu {

    private static final long serialVersionUID = 1L;

    public CombatDejaEnCoursException() {
        super(
                CodeErreur.COMBAT_DEJA_EN_COURS,
                "Un combat est déjà en cours dans cette partie."
        );
    }
}