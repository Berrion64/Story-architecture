package epic.journal;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class JournalMemoire implements Journal {
    private final Clock horloge;
    private final Map<String, List<Evenement>> evenementsParPartie = new HashMap<>();

    public JournalMemoire(Clock horloge) {
        this.horloge = horloge;
    }

    @Override
    public synchronized void logEvenement(String partieId, String message) {
        Objects.requireNonNull(partieId, "partieId");
        Objects.requireNonNull(message, "message");
        List<Evenement> evenements = evenementsParPartie.computeIfAbsent(partieId, id -> new ArrayList<>());
        evenements.add(new Evenement(evenements.size() + 1, horloge.instant(), message));
    }

    @Override
    public synchronized List<Evenement> consulter(String partieId) {
        return List.copyOf(evenementsParPartie.getOrDefault(partieId, List.of()));
    }
}
