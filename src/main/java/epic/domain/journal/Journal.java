package epic.domain.journal;
import combat.domain.JournalEvenements;

public interface Journal extends JournalEvenements {

    @Override
    void logEvenement(String partieId, String message);

    Page<Evenement> consulter(String partieId, Pagination pagination);
}
