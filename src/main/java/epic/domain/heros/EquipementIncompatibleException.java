package epic.domain.heros;

import epic.domain.erreur.CodeErreur;
import epic.domain.erreur.ErreurJeu;

public class EquipementIncompatibleException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public EquipementIncompatibleException(ClasseHeros classe, String nomObjet) {
        super(CodeErreur.EQUIPEMENT_INCOMPATIBLE, classe.getNom() + " ne peut pas utiliser « " + nomObjet + " »");
    }
}
