package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class HerosHorsCombatException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosHorsCombatException(String nomHeros, String action) {
        super(CodeErreur.HEROS_HORS_COMBAT, nomHeros + " est hors combat et ne peut pas " + action);
    }
}
