package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;
import epic.domain.hero.heroClass.HeroClass;

public class EquipementIncompatibleException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public EquipementIncompatibleException(ClasseHeros classe, String nomObjet) {
        this(classe.getNom(), nomObjet);
    }

    public EquipementIncompatibleException(HeroClass classe, String nomObjet) {
        this(classe.name(), nomObjet);
    }

    private EquipementIncompatibleException(String classe, String nomObjet) {
        super(
                CodeErreur.EQUIPEMENT_INCOMPATIBLE,
                classe + " ne peut pas utiliser « " + nomObjet + " »"
        );
    }
}