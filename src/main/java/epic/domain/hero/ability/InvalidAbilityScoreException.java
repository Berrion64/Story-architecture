package epic.domain.hero.ability;

public final class InvalidAbilityScoreException extends IllegalArgumentException {

    public InvalidAbilityScoreException() {
        super("Base score must be 3 to 18");
    }
}
