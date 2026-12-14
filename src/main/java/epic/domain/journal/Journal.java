package epic.domain.journal;

public interface Journal {

    void logEvenement(String partieId, String message);

    Page<Evenement> consulter(String partieId, Pagination pagination);
}
