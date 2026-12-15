package epic.domain.hero.inventory;

public final class HeroOutOfCombatException extends RuntimeException {

    public HeroOutOfCombatException() {
        super("The hero is eliminated from a game in progress");
    }
}
