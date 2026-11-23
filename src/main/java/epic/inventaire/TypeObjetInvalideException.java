package epic.inventaire;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class TypeObjetInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public TypeObjetInvalideException(String nomObjet, String typeAttendu) {
        super(CodeErreur.TYPE_OBJET_INVALIDE, "« " + nomObjet + " » n'est pas " + typeAttendu);
    }
}
