package epic.shared;

/** Erreur métier -> convertie en JSON standard par GestionErreurs (§18 du PDF). */
public class ErreurJeu extends RuntimeException {
    private final CodeErreur code;
    private final int statut;

    public ErreurJeu(CodeErreur code, String message, int statut) {
        super(message);
        this.code = code;
        this.statut = statut;
    }
    public ErreurJeu(CodeErreur code, String message) { this(code, message, 400); }

    public CodeErreur getCode() { return code; }
    public int getStatut() { return statut; }
}
