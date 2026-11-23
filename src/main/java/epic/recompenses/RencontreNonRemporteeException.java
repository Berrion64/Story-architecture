package epic.recompenses;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class RencontreNonRemporteeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public RencontreNonRemporteeException(String rencontreId) {
        super(CodeErreur.RENCONTRE_NON_REMPORTEE, "Aucune rencontre remportée « " + rencontreId + " » dans cette partie");
    }
}
