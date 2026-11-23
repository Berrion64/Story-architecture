package epic.modele;

import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

public class NomHerosInvalideException extends ErreurJeu {
    private static final long serialVersionUID = 1L;

    public NomHerosInvalideException(String nom) {
        super(CodeErreur.NOM_INVALIDE, "Le nom « " + nom + " » doit contenir de 2 à 30 lettres ou espaces, sans espace au début ni à la fin");
    }
}
