package epic.domain.partie;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public final class CombatIntrouvableException extends ErreurJeu {

    private static final long serialVersionUID = 1L;

    public CombatIntrouvableException(String partieId) {
        super(
                CodeErreur.COMBAT_INTROUVABLE,
                "Aucun combat trouvé pour la partie : " + partieId
        );
    }
}