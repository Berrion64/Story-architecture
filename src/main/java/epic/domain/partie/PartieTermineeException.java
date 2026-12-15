package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class PartieTermineeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public PartieTermineeException(String action) {
        super(CodeErreur.PARTIE_TERMINEE, "La partie est terminée : le groupe ne peut plus " + action);
    }
}
