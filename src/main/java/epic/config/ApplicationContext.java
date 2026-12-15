package epic.config;

import epic.equipment.EquipmentInstaller;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;
import epic.installer.HeroInventoryInstaller;
import epic.application.player.session.BearerTokenAuthenticator;
import epic.application.player.session.TokenService;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.repository.PlayerRepository;
import epic.infrastructure.DesAleatoires;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.infrastructure.security.Argon2PasswordHasher;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.EpicInstaller;
import epic.installer.PlayerHeroInstaller;
import epic.lobby.infrastructure.AuthenticationAdapter;
import epic.lobby.infrastructure.HeroCatalogAdapter;
import epic.lobby.infrastructure.PlayerDirectoryAdapter;
import epic.lobby.infrastructure.InMemoryLobbyRepository;
import epic.lobby.infrastructure.ActiveGamesAdapter;
import epic.lobby.installer.LobbyInstaller;
import org.glassfish.jersey.server.ResourceConfig;
import epic.lobby.infrastructure.GameCreatorAdapter;
import epic.game.infrastructure.InMemoryGameRepository;
import epic.game.infrastructure.UuidGameIdGenerator;
import epic.game.infrastructure.HeroGatewayAdapter;
import epic.game.infrastructure.LobbyGatewayAdapter;
import epic.lobby.application.StartFreeForAllUseCase;
import epic.api.partie.PartieResource;
import epic.application.partie.ConsulterPartie;
import epic.game.api.GameAccessForbiddenExceptionMapper;
import epic.game.api.GameNotFoundExceptionMapper;
import epic.game.api.NotEnoughPlayersExceptionMapper;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;
import epic.game.infrastructure.GameParticipationAdapter;
import epic.installer.HeroItemUseInstaller;

import java.time.Clock;

public class ApplicationContext {

    public static ResourceConfig createResourceConfig() {
        ResourceConfig config = new ResourceConfig();

        PlayerRepository players = new InMemoryPlayerRepository();
        HeroRepository heroes = new InMemoryHeroRepository();
        TokenService tokenService = new HmacJwtTokenService();

        Stockage stockage = Stockage.enMemoire(
                Clock.systemUTC()
        );

        new PlayerHeroInstaller().register(
                config,
                players,
                heroes,
                new Argon2PasswordHasher(),
                tokenService,
                stockage.catalogue()
        );

        var lobbies = new InMemoryLobbyRepository();
        var games = new InMemoryGameRepository();

        var activeGames = new ActiveGamesAdapter(
                stockage.depots(),
                games
        );

        var startFreeForAll = new StartFreeForAllUseCase(
                lobbies,
                activeGames,
                new epic.game.application.StartGameUseCase(
                        games,
                        new LobbyGatewayAdapter(lobbies),
                        new HeroGatewayAdapter(heroes),
                        new UuidGameIdGenerator()
                )
        );

        new LobbyInstaller(
                lobbies,
                new HeroCatalogAdapter(heroes),
                new PlayerDirectoryAdapter(players),
                activeGames,
                new AuthenticationAdapter(
                        new BearerTokenAuthenticator(tokenService)
                ),
                new GameCreatorAdapter(stockage.depots())
        ).install(config, startFreeForAll);

        new EquipmentInstaller().install(config);
        new HeroInventoryInstaller().register(
                config,
                heroes,
                new InMemoryEquipmentRepository(),
                stockage.catalogue()
        );

        EpicInstaller epicInstaller = new EpicInstaller(
                stockage,
                new DesAleatoires(),
                heroes
        );

        epicInstaller.installerInventaire(config);
        epicInstaller.installerRepos(config);
        config.register(
                new PartieResource(
                        new ConsulterPartie(
                                stockage.depots(),
                                heroes
                        ),
                        games
                )
        );

        config.register(GameAccessForbiddenExceptionMapper.class);
        config.register(GameNotFoundExceptionMapper.class);
        epicInstaller.installerRencontres(config);
        epicInstaller.installerRecompenses(config);
        epicInstaller.installerJournal(config);
        new HeroItemUseInstaller().register(
                config,
                heroes,
                new InMemoryEquipmentRepository(),
                new GameParticipationAdapter(games),
                new DesAleatoires()
        );
        config.register(NotEnoughPlayersExceptionMapper.class);

        return config;
    }
}