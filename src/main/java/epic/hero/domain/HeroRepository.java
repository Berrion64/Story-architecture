package epic.hero.domain;

import java.util.List;
import java.util.Optional;

public interface HeroRepository {

    HeroId nextId();

    void save(Hero hero) throws HeroNameTakenException;

    List<Hero> findAllOwnedBy(PlayerId owner);

    Optional<Hero> findById(HeroId id);

    default Hero get(HeroId id) throws HeroNotFoundException {
        return findById(id).orElseThrow(() -> new HeroNotFoundException(id));
    }
}
