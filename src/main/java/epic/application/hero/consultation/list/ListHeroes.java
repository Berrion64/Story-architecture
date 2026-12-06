package epic.application.hero.consultation.list;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.repository.PlayerRepository;

import java.util.List;
import java.util.NoSuchElementException;

public final class ListHeroes {

    private final PlayerRepository players;
    private final HeroRepository heroes;

    public ListHeroes(PlayerRepository players, HeroRepository heroes) {
        this.players = players;
        this.heroes = heroes;
    }

    public List<Hero> execute(PlayerId owner) {
        players.findById(owner)
                .orElseThrow(() -> new NoSuchElementException("Player not found"));
        return heroes.findByOwner(owner);
    }
}
