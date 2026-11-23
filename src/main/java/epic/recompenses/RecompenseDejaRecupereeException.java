package epic.recompenses;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class RecompenseDejaRecupereeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public RecompenseDejaRecupereeException(String nomRencontre) {
        super(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, "Les récompenses de « " + nomRencontre + " » ont déjà été récupérées");
    }
}
