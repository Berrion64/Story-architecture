package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class MagieInsuffisanteException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public MagieInsuffisanteException(int cout, int disponible) {
        super(CodeErreur.MAGIE_INSUFFISANTE, "Magie insuffisante : " + cout + " requis, " + disponible + " disponible");
    }
}
