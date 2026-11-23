package epic.ports;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class PartieIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public PartieIntrouvableException(String partieId) {
        super(CodeErreur.PARTIE_INTROUVABLE, "Partie " + partieId + " introuvable");
    }
}
