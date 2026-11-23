package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class PartieTermineeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public PartieTermineeException(String action) {
        super(CodeErreur.PARTIE_TERMINEE, "La partie est terminée : le groupe ne peut plus " + action);
    }
}
