package epic.application.hero.consultation;

public final class HeroNotFoundException extends RuntimeException {

    public HeroNotFoundException() {
        super("Hero not found");
    }
}
