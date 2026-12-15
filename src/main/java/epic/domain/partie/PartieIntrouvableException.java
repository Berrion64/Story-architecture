package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class PartieIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public PartieIntrouvableException(String partieId) {
        super(CodeErreur.PARTIE_INTROUVABLE, "Partie " + partieId + " introuvable");
    }
}
