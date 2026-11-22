package epic.journal;

import epic.ports.DepotParties;

import java.util.List;

/** Cas d'utilisation « consulter le journal des événements » (§18 du PDF). */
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
