package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class HerosIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosIntrouvableException(String herosId) {
        super(CodeErreur.HEROS_INTROUVABLE, "Héros " + herosId + " introuvable");
    }
}
