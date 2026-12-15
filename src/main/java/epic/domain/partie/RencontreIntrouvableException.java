package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class RencontreIntrouvableException extends ErreurJeu {

    private static final long serialVersionUID = 1L;

    public RencontreIntrouvableException(String rencontreId) {
        super(
                CodeErreur.RENCONTRE_INTROUVABLE,
                "Rencontre introuvable : " + rencontreId
        );
    }
}