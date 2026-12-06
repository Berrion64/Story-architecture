package epic.infrastructure.persistence.memory.hero;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.DuplicateHeroNameException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;

import java.util.*;

public final class InMemoryHeroRepository implements HeroRepository {

    private final Map<HeroId, Hero> heroes = new LinkedHashMap<>();
    private final Set<String> names = new HashSet<>();

    @Override
    public synchronized void add(Hero hero) {
        if (heroes.containsKey(hero.getId())) {
            throw new IllegalArgumentException("Duplicate hero ID");
        }
        if (!names.add(hero.getName().uniquenessKey())) {
            throw new DuplicateHeroNameException();
        }
        heroes.put(hero.getId(), hero);
    }

    @Override
    public synchronized Optional<Hero> findById(HeroId id) {
        return Optional.ofNullable(heroes.get(id));
    }

    @Override
    public synchronized List<Hero> findByOwner(PlayerId owner) {
        return heroes.values().stream()
                .filter(hero -> hero.getOwnerId().equals(owner))
                .toList();
    }
}
