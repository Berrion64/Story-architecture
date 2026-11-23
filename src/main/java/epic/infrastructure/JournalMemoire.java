package epic.infrastructure;

import epic.domain.erreur.Exiger;
import epic.domain.journal.Evenement;
import epic.domain.journal.Journal;
import epic.domain.journal.Page;
import epic.domain.journal.Pagination;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JournalMemoire implements Journal {
    private final Clock horloge;
    private final Map<String, List<Evenement>> evenementsParPartie = new HashMap<>();

    public JournalMemoire(Clock horloge) {
        this.horloge = horloge;
    }

    @Override
    public synchronized void logEvenement(String partieId, String message) {
        Exiger.texte(partieId, "partieId");
        List<Evenement> evenements = evenementsParPartie.computeIfAbsent(partieId, id -> new ArrayList<>());
        evenements.add(new Evenement(evenements.size() + 1, horloge.instant(), message));
    }

    @Override
    public synchronized Page<Evenement> consulter(String partieId, Pagination pagination) {
        return Page.de(evenementsParPartie.getOrDefault(partieId, List.of()), pagination);
    }
}
