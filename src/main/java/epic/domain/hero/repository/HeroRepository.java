package epic.domain.hero.repository;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.heros.HerosIntrouvableException;
import epic.domain.player.identity.PlayerId;

import java.util.List;
import java.util.Optional;

// TODO(B, C, D, E) : Partager le dépôt et les identifiants du héros entre les modules.
public interface HeroRepository {

    void add(Hero hero);

    void save(Hero hero);

    Optional<Hero> findById(HeroId id);

    default Hero getByIdOrThrow(HeroId id) {
        return findById(id)
                .orElseThrow(() -> new HerosIntrouvableException(id));
    }

    List<Hero> findByOwner(PlayerId owner);
}
