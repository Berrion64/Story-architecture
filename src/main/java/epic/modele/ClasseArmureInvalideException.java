package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class ClasseArmureInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ClasseArmureInvalideException(int classeArmure) {
        super(CodeErreur.PARAMETRE_INVALIDE, "La classe d'armure doit être positive (reçu : " + classeArmure + ")");
    }
}
