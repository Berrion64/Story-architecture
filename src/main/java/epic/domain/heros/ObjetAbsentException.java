package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class ObjetAbsentException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ObjetAbsentException(String objetId) {
        super(CodeErreur.OBJET_INTROUVABLE, "Objet " + objetId + " absent de l'inventaire");
    }
}
