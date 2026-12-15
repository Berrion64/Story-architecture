package epic.domain.hero.identity;

public final class InvalidHeroNameException extends IllegalArgumentException {

    public InvalidHeroNameException() {
        super("Hero name must contain 2 to 30 letters or spaces, without outer spaces");
    }
}
