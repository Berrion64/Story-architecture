package combat.domain;

@FunctionalInterface
public interface JournalEvenements {
    void logEvenement(String partieId, String message);
}
