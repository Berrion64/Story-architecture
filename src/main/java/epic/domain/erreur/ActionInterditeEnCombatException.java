package epic.domain.erreur;

public class ActionInterditeEnCombatException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ActionInterditeEnCombatException(String action) {
        super(CodeErreur.ACTION_INTERDITE_EN_COMBAT, "Impossible de " + action + " pendant un combat : utilisez les actions de combat");
    }
}
