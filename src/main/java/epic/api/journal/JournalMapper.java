package epic.api.journal;

import epic.application.journal.ConsulterJournalCommande;
import epic.application.journal.PageEvenementsOutput;

final class JournalMapper {
    private JournalMapper() {}

    static ConsulterJournalCommande versCommande(String partieId, int page, int taille) {
        return new ConsulterJournalCommande(partieId, page, taille);
    }

    static PageEvenementsResponse versReponse(PageEvenementsOutput page) {
        return new PageEvenementsResponse(page.elements().stream()
                .map(evenement -> new EvenementResponse(evenement.numero(), evenement.horodatage(), evenement.message()))
                .toList(), page.page(), page.taille(), page.totalElements(), page.totalPages());
    }
}
