package epic.journal;

import java.util.List;

public interface Journal {
    void logEvenement(String partieId, String message);

    List<Evenement> consulter(String partieId);
}
