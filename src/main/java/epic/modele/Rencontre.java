package epic.modele;

import java.util.List;

public record Rencontre(String id, String nom, int xpTotal, List<String> butin) {
    public Rencontre {
        if (xpTotal < 0) {
            throw new ExperienceNegativeException(xpTotal);
        }
        butin = butin == null ? List.of() : List.copyOf(butin);
    }
}
