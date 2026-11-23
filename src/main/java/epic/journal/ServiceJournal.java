package epic.journal;

import epic.ports.DepotParties;

import java.util.List;

public class ServiceJournal {
    private final DepotParties parties;
    private final Journal journal;

    public ServiceJournal(DepotParties parties, Journal journal) {
        this.parties = parties;
        this.journal = journal;
    }

    public List<Evenement> consulter(String partieId) {
        parties.obtenirPartie(partieId);
        return journal.consulter(partieId);
    }
}
