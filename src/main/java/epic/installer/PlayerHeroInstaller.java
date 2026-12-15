package epic.installer;

import epic.api.error.PlayerHeroErrorMappers;
import epic.api.hero.resource.HeroResource;
import epic.api.hero.resource.MyHeroesResource;
import epic.api.player.resource.PlayerResource;
import epic.api.security.AuthenticationFilter;
import epic.api.session.resource.SessionResource;
import epic.application.hero.consultation.details.GetHero;
import epic.application.hero.consultation.list.ListHeroes;
import epic.application.hero.consultation.sheet.GetHeroSheet;
import epic.application.hero.creation.CreateHero;
import epic.application.player.consultation.GetPlayerProfile;
import epic.application.player.creation.CreatePlayer;
import epic.application.player.session.BearerTokenAuthenticator;
import epic.application.player.session.Login;
import epic.application.player.session.TokenService;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHasher;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.security.Argon2PasswordHasher;
import epic.infrastructure.security.HmacJwtTokenService;
import org.glassfish.jersey.server.ResourceConfig;

public final class PlayerHeroInstaller {

    public void register(
            ResourceConfig config,
            PlayerRepository players,
            HeroRepository heroes
    ) {
        register(
                config,
                players,
                heroes,
                new Argon2PasswordHasher(),
                new HmacJwtTokenService()
        );
    }

    public void register(
            ResourceConfig config,
            PlayerRepository players,
            HeroRepository heroes,
            PasswordHasher passwordHasher,
            TokenService tokenService
    ) {
        register(
                config,
                players,
                heroes,
                passwordHasher,
                tokenService,
                CatalogueMemoire.parDefaut()
        );
    }

    public void register(
            ResourceConfig config,
            PlayerRepository players,
            HeroRepository heroes,
            PasswordHasher passwordHasher,
            TokenService tokenService,
            CatalogueMemoire catalogue
    ) {
        config.register(
                new AuthenticationFilter(
                        new BearerTokenAuthenticator(tokenService)
                )
        );

        config.register(new PlayerResource(
                new CreatePlayer(players, passwordHasher),
                new GetPlayerProfile(players)
        ));

        config.register(
                new SessionResource(
                        new Login(players, passwordHasher, tokenService)
                )
        );

        CreateHero createHero = new CreateHero(
                players,
                heroes,
                new HeroFactory(
                        new EquipementInitial(
                                catalogue,
                                new Equipement(
                                        RestrictionsClasse.parDefaut()
                                )
                        )
                )
        );
        ListHeroes listHeroes = new ListHeroes(players, heroes);

        config.register(new HeroResource(
                createHero,
                listHeroes,
                new GetHero(heroes)
        ));

        config.register(new MyHeroesResource(
                createHero,
                listHeroes,
                new GetHeroSheet(heroes)
        ));

        config.register(PlayerHeroErrorMappers.Invalid.class);
        config.register(PlayerHeroErrorMappers.BadRequest.class);
        config.register(PlayerHeroErrorMappers.NotAuthenticated.class);
        config.register(PlayerHeroErrorMappers.InvalidCredentials.class);
        config.register(PlayerHeroErrorMappers.Forbidden.class);
        config.register(PlayerHeroErrorMappers.PlayerNotFound.class);
        config.register(PlayerHeroErrorMappers.Missing.class);
        config.register(PlayerHeroErrorMappers.DuplicateHero.class);
        config.register(PlayerHeroErrorMappers.DuplicatePseudonym.class);
        config.register(PlayerHeroErrorMappers.DuplicateEmail.class);
        config.register(PlayerHeroErrorMappers.PasswordTooShort.class);
        config.register(PlayerHeroErrorMappers.InvalidHeroName.class);
        config.register(PlayerHeroErrorMappers.InvalidAbilityScore.class);
        config.register(PlayerHeroErrorMappers.HeroNotFound.class);
    }
}