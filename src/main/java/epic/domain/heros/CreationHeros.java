package epic.domain.heros;

import epic.domain.erreur.Exiger;

public record CreationHeros(String id, NomHeros nom, ClasseHeros classe, Caracteristiques caracteristiques,
                            int pvMax, int magieMax) {

    public CreationHeros {
        Exiger.texte(id, "id");
        Exiger.present(nom, "nom");
        Exiger.present(classe, "classe");
        Exiger.present(caracteristiques, "caracteristiques");
    }
}
