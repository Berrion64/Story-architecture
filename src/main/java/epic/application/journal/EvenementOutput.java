package epic.application.journal;

import epic.domain.journal.Evenement;

public record EvenementOutput(int numero, String horodatage, String message) {

    public static EvenementOutput de(Evenement evenement) {
        return new EvenementOutput(evenement.numero(), evenement.horodatage().toString(), evenement.message());
    }
}
