package epic.hero.domain;

public class InvalidHitPointsException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidHitPointsException(int current, int max, int minimumMax) {
        super("Les points de vie actuels (" + current + ") restent entre 0 et le maximum (" + max
                + "), et le maximum est d'au moins " + minimumMax + ".");
    }
}
