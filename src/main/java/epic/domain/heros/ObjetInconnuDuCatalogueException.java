package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class ObjetInconnuDuCatalogueException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ObjetInconnuDuCatalogueException(String cle) {
        super(CodeErreur.OBJET_INTROUVABLE, "Objet « " + cle + " » inconnu du catalogue");
    }
}
