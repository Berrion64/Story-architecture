package epic.domain.recompense;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class RecompenseDejaRecupereeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public RecompenseDejaRecupereeException(String nomRencontre) {
        super(CodeErreur.RECOMPENSE_DEJA_RECUPEREE, "Les récompenses de « " + nomRencontre + " » ont déjà été récupérées");
    }
}
