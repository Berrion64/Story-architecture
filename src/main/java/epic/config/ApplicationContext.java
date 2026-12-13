package epic.config;

import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.repository.PlayerRepository;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.installer.PlayerHeroInstaller;
import org.glassfish.jersey.server.ResourceConfig;

public class ApplicationContext {

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig = new ResourceConfig();

        PlayerRepository playerRepository = new InMemoryPlayerRepository();
        HeroRepository heroRepository = new InMemoryHeroRepository();

        new PlayerHeroInstaller().register(
                resourceConfig,
                playerRepository,
                heroRepository
        );

        return resourceConfig;
    }
}