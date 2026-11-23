package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class DeInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public DeInvalideException(int nb, int faces) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Dé invalide : " + nb + "d" + faces);
    }
}
