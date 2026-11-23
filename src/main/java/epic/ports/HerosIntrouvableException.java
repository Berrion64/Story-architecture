package epic.ports;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class HerosIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosIntrouvableException(String herosId) {
        super(CodeErreur.HEROS_INTROUVABLE, "Héros " + herosId + " introuvable");
    }
}
