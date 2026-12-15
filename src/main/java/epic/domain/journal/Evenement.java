package epic.domain.journal;

import epic.domain.erreur.Exiger;

import java.time.Instant;

public record Evenement(int numero, Instant horodatage, String message) {

    public Evenement {
        Exiger.present(horodatage, "horodatage");
        Exiger.texte(message, "message");
    }
}
