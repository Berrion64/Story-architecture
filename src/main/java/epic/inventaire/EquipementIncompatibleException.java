package epic.inventaire;

import epic.modele.ClasseHeros;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class EquipementIncompatibleException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public EquipementIncompatibleException(ClasseHeros classe, String nomObjet) {
        super(CodeErreur.EQUIPEMENT_INCOMPATIBLE, classe.getNom() + " ne peut pas utiliser « " + nomObjet + " »");
    }
}
