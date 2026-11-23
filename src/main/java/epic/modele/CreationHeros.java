package epic.modele;

import java.util.Map;

public record CreationHeros(String id, String nom, String espece, ClasseHeros classe,
                            Map<Caracteristique, Integer> caracteristiques, int pvMax, int magieMax) {
    public CreationHeros {
        caracteristiques = Map.copyOf(caracteristiques);
    }
}
