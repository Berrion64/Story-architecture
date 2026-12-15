package epic.domain.erreur;

public abstract class ErreurJeu extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final CodeErreur code;

    protected ErreurJeu(CodeErreur code, String message) {
        super(message);
        this.code = code;
    }

    public CodeErreur getCode() { return code; }
}
