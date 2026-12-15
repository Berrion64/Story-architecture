package epic.application.journal;

import epic.domain.journal.Evenement;
import epic.domain.journal.Journal;
import epic.domain.journal.Page;
import epic.domain.journal.Pagination;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;

public class ConsulterJournal {
    private final DepotParties parties;
    private final Journal journal;

    public ConsulterJournal(DepotParties parties, Journal journal) {
        this.parties = parties;
        this.journal = journal;
    }

    public PageEvenementsOutput executer(ConsulterJournalCommande commande) {
        Partie partie = parties.obtenirPartie(commande.partieId());
        Pagination pagination = new Pagination(commande.page(), commande.taille());
        Page<Evenement> page = journal.consulter(partie.getId(), pagination);
        return new PageEvenementsOutput(page.elements().stream().map(EvenementOutput::de).toList(),
                pagination.page(), pagination.taille(), page.totalElements(), page.totalPages());
    }
}
