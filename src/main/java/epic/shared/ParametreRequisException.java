package epic.shared;

public class ParametreRequisException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ParametreRequisException(String nomParametre) {
        super(CodeErreur.PARAMETRE_INVALIDE, "Paramètre « " + nomParametre + " » requis");
    }
}
