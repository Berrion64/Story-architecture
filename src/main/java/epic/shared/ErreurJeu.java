package epic.shared;

/** Erreur métier : convertie en réponse JSON standard par {@code GestionErreurs} (§18 du PDF). */
public class ErreurJeu extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final CodeErreur code;

    public ErreurJeu(CodeErreur code, String message) {
        super(message);
        this.code = code;
    }

    public CodeErreur getCode() { return code; }
}
