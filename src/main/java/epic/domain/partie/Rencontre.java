package epic.domain.partie;

import epic.domain.erreur.Exiger;
import epic.domain.progression.ExperienceNegativeException;

import java.util.List;

public record Rencontre(String id, String nom, int xpTotal, List<String> butin) {
    public Rencontre {
        Exiger.texte(id, "id");
        Exiger.texte(nom, "nom");
        if (xpTotal < 0) {
            throw new ExperienceNegativeException(xpTotal);
        }
        butin = butin == null ? List.of() : List.copyOf(butin);
    }
}
