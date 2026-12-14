package epic.application.combat;
import epic.domain.erreur.CodeErreur; import epic.domain.erreur.ErreurJeu;
public final class ErreurAttaque extends ErreurJeu { private static final long serialVersionUID=1L; public ErreurAttaque(CodeErreur code,String message){super(code,message);} }
