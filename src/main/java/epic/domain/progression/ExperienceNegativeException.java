package epic.domain.progression;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class ExperienceNegativeException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public ExperienceNegativeException(int experience) {
        super(CodeErreur.PARAMETRE_INVALIDE, "L'expérience ne peut pas être négative : " + experience);
    }
}
