package epic.hero.domain;

public class InvalidAbilityScoreException extends DomainException {
    private static final long serialVersionUID = 1L;

    private InvalidAbilityScoreException(String message) {
        super(message);
    }

    public static InvalidAbilityScoreException outsideChosenRange(
            Ability ability, int value, int minimum, int maximum) {
        return new InvalidAbilityScoreException("La caractéristique " + ability + " doit être comprise entre "
                + minimum + " et " + maximum
                + " (valeur reçue : " + value + ").");
    }

    public static InvalidAbilityScoreException outsideRange(int value) {
        return new InvalidAbilityScoreException("Une caractéristique doit être comprise entre "
                + AbilityScore.MINIMUM + " et " + AbilityScore.MAXIMUM + " (valeur : " + value + ").");
    }
}
