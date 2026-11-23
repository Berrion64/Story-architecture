package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class CaracteristiqueInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public CaracteristiqueInvalideException(Caracteristique caracteristique, Integer valeur) {
        super(CodeErreur.CARACTERISTIQUE_INVALIDE, caracteristique.getNom() + " doit valoir entre " + Caracteristiques.VALEUR_MIN + " et " + Caracteristiques.VALEUR_MAX + " (reçu : " + valeur + ")");
    }
}
