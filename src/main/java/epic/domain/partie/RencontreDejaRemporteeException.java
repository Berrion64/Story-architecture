package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class RencontreDejaRemporteeException extends ErreurJeu {

    private static final long serialVersionUID = 1L;

    public RencontreDejaRemporteeException(String rencontreId) {
        super(
                CodeErreur.RENCONTRE_DEJA_REMPORTEE,
                "Cette rencontre a déjà été remportée : " + rencontreId
        );
    }
}