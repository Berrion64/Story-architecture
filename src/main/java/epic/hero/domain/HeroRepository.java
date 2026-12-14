package epic.hero.domain;

public interface HeroRepository {

    HeroId nextId();

    void save(Hero hero) throws HeroNameTakenException;
}
