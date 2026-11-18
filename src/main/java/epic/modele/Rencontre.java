package epic.modele;

import java.util.List;

/** Rencontre terminée (fournie par D). butin = clés du catalogue, peut être null. */
public record Rencontre(String id, String nom, int xpTotal, List<String> butin) {}
