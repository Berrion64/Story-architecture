package epic.domain.hero.repository;

public final class DuplicateHeroNameException extends RuntimeException {

    public DuplicateHeroNameException() {
        super("Hero name already exists");
    }
}
