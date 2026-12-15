package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class DeInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public DeInvalideException(int nb, int faces) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Dé invalide : " + nb + "d" + faces);
    }
}
