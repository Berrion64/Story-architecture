package epic.progression;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class TableNiveauxInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public TableNiveauxInvalideException(String raison) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Table de niveaux invalide : " + raison);
    }
}
