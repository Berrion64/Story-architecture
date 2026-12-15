package epic.game.infrastructure;

import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.game.application.port.HeroGateway;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;

import java.util.Optional;

public final class HeroGatewayAdapter implements HeroGateway {

    private final HeroRepository heroes;

    public HeroGatewayAdapter(HeroRepository heroes) {
        this.heroes = heroes;
    }

    @Override
    public Optional<GameParticipant> findById(String heroId) {
        HeroId id;

        try {
            id = HeroId.from(heroId);
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }

        return heroes.findById(id)
                .map(hero -> new GameParticipant(
                        hero.getId().toString(),
                        hero.getName().value(),
                        hero.getOwnerId().toString(),
                        hero.getLevel(),
                        new HitPoints(
                                hero.getHitPoints().current(),
                                hero.getHitPoints().max()
                        )
                ));
    }
}