package epic.journal;

import java.time.Instant;

public record Evenement(int numero, Instant horodatage, String message) {}
