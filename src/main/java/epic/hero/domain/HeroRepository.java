package epic.hero.domain;

import java.util.List;

public interface HeroRepository {

    HeroId nextId();

    void save(Hero hero) throws HeroNameTakenException;

    List<Hero> findAllOwnedBy(PlayerId owner);
}
