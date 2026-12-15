package epic.domain.recompense;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class HerosHorsGroupeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosHorsGroupeException(String nomHeros) {
        super(CodeErreur.HEROS_HORS_GROUPE, nomHeros + " ne fait pas partie du groupe de cette partie");
    }
}
