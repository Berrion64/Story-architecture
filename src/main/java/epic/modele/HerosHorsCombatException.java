package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class HerosHorsCombatException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosHorsCombatException(String nomHeros, String action) {
        super(CodeErreur.HEROS_HORS_COMBAT, nomHeros + " est hors combat et ne peut pas " + action);
    }
}
