package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import epic.domain.hero.identity.HeroId;

public class HerosIntrouvableException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public HerosIntrouvableException(HeroId id) {
        super(CodeErreur.HEROS_INTROUVABLE, "Héros " + id + " introuvable");
    }

    public HerosIntrouvableException(String id) {
        super(CodeErreur.HEROS_INTROUVABLE, "Héros " + id + " introuvable");
    }
}