package epic.installer;

import epic.api.error.PlayerHeroErrorMappers;
import epic.api.hero.resource.HeroResource;
import epic.api.player.resource.PlayerResource;
import epic.application.hero.consultation.details.GetHero;
import epic.application.hero.consultation.list.ListHeroes;
import epic.application.hero.creation.CreateHero;
import epic.application.player.creation.CreatePlayer;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.repository.PlayerRepository;
import org.glassfish.jersey.server.ResourceConfig;

public final class PlayerHeroInstaller {

    // TODO(Équipe) : Appeler cet installateur depuis EpicInstaller avec les dépôts communs, sans créer de stockage parallèle.
    public void register(ResourceConfig config, PlayerRepository players, HeroRepository heroes) {
        config.register(new PlayerResource(new CreatePlayer(players)));
        config.register(new HeroResource(
                new CreateHero(players, heroes, new HeroFactory()),
                new ListHeroes(players, heroes),
                new GetHero(heroes)
        ));
        config.register(PlayerHeroErrorMappers.Invalid.class);
        config.register(PlayerHeroErrorMappers.Missing.class);
        config.register(PlayerHeroErrorMappers.Duplicate.class);
    }
}
