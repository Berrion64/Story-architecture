package epic.domain.progression;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class TableNiveauxInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public TableNiveauxInvalideException(String raison) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Table de niveaux invalide : " + raison);
    }
}
