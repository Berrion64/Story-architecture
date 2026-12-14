package epic.hero.installer;

import epic.hero.api.DomainExceptionMapper;
import epic.hero.api.HeroResource;
import epic.hero.api.MalformedJsonExceptionMapper;
import epic.hero.api.UnexpectedExceptionMapper;
import epic.hero.api.ValidationExceptionMapper;
import epic.hero.application.CreateHeroUseCase;
import epic.hero.application.GetHeroUseCase;
import epic.hero.application.HeroOutputAssembler;
import epic.hero.application.ListHeroesUseCase;
import epic.hero.domain.HeroFactory;
import epic.hero.infrastructure.InMemoryStorage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

public class HeroInstaller {
    private final InMemoryStorage storage;

    public HeroInstaller(InMemoryStorage storage) {
        this.storage = storage;
    }

    public ResourceConfig install(ResourceConfig config) {
        HeroOutputAssembler assembler = new HeroOutputAssembler();
        CreateHeroUseCase createHero = new CreateHeroUseCase(new HeroFactory(), storage.heroes(), assembler);

        config.register(JacksonFeature.withoutExceptionMappers());
        ListHeroesUseCase listHeroes = new ListHeroesUseCase(storage.heroes(), assembler);

        GetHeroUseCase getHero = new GetHeroUseCase(storage.heroes(), assembler);

        config.register(new HeroResource(storage.authentication(), createHero, listHeroes, getHero));
        config.register(new DomainExceptionMapper());
        config.register(new ValidationExceptionMapper());
        config.register(new MalformedJsonExceptionMapper());
        config.register(new UnexpectedExceptionMapper());
        return config;
    }
}
