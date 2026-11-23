package epic.modele;

import epic.shared.Exiger;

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
