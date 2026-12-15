package epic.domain.journal;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class PaginationInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public PaginationInvalideException(int page, int taille) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Pagination invalide (page " + page + ", taille " + taille
                + ") : la page commence à 0 et la taille va de 1 à " + Pagination.TAILLE_MAX);
    }
}
