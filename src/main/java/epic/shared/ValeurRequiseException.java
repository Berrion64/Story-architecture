package epic.shared;

public class ValeurRequiseException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ValeurRequiseException(String champ) {
        super(CodeErreur.PARAMETRE_INVALIDE, "« " + champ + " » est requis");
    }
}
