package epic.journal;

import java.time.Instant;

/** Une ligne du journal : numéro d'ordre dans la partie (à partir de 1), horodatage et message. */
public record Evenement(int numero, Instant horodatage, String message) {}
