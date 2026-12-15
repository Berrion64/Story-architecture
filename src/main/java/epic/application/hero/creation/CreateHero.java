package epic.application.hero.creation;

import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.repository.PlayerRepository;

import java.util.NoSuchElementException;

public final class CreateHero {

    private final PlayerRepository players;
    private final HeroRepository heroes;
    private final HeroFactory factory;

    public CreateHero(PlayerRepository players, HeroRepository heroes, HeroFactory factory) {
        this.players = players;
        this.heroes = heroes;
        this.factory = factory;
    }

    public Hero execute(CreateHeroCommand command) {
        players.findById(command.ownerId())
                .orElseThrow(() -> new NoSuchElementException("Player not found"));

        Hero hero = factory.create(
                command.ownerId(),
                new HeroName(command.name()),
                command.species(),
                command.heroClass(),
                command.abilities()
        );
        heroes.add(hero);
        return hero;
    }
}
