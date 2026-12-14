package epic.hero.infrastructure;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroId;
import epic.hero.domain.HeroNameTakenException;
import epic.hero.domain.HeroRepository;
import epic.hero.domain.PlayerId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryHeroRepository implements HeroRepository {
    private final Map<HeroId, Hero> heroes = new LinkedHashMap<>();
    private long sequence;

    @Override
    public synchronized HeroId nextId() {
        HeroId candidate;
        do {
            candidate = new HeroId("h-" + ++sequence);
        } while (heroes.containsKey(candidate));
        return candidate;
    }

    @Override
    public synchronized void save(Hero hero) {
        if (isNameTakenByAnotherHero(hero)) {
            throw new HeroNameTakenException(hero.name());
        }
        heroes.put(hero.id(), hero);
    }

    @Override
    public synchronized List<Hero> findAllOwnedBy(PlayerId owner) {
        return heroes.values().stream().filter(hero -> hero.ownerId().equals(owner)).toList();
    }

    @Override
    public synchronized Optional<Hero> findById(HeroId id) {
        return Optional.ofNullable(heroes.get(id));
    }

    private boolean isNameTakenByAnotherHero(Hero hero) {
        return heroes.values().stream()
                .filter(existing -> !existing.equals(hero))
                .anyMatch(existing -> hero.name().isSameAs(existing.name()));
    }
}
