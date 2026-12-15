package epic.lobby.installer;

import epic.lobby.api.DomainExceptionMapper;
import epic.lobby.application.StartFreeForAllUseCase;
import epic.lobby.api.LobbyResource;
import epic.lobby.api.MalformedJsonExceptionMapper;
import epic.lobby.api.UnexpectedExceptionMapper;
import epic.lobby.api.ValidationExceptionMapper;
import epic.lobby.application.Authentication;
import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.HeroCatalog;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerDirectory;
import epic.lobby.infrastructure.InMemoryStorage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import epic.lobby.application.JoinLobbyUseCase;
import epic.lobby.application.LeaveLobbyUseCase;
import epic.lobby.application.ListLobbiesUseCase;
import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.GameCreator;
import epic.lobby.application.StartGameUseCase;
import epic.lobby.infrastructure.GameCreatorAdapter;
import epic.infrastructure.DepotsMemoire;

public class LobbyInstaller {

    private final LobbyRepository lobbies;
    private final HeroCatalog heroes;
    private final PlayerDirectory players;
    private final ActiveGames activeGames;
    private final Authentication authentication;
    private final GameCreator games;

    public LobbyInstaller(InMemoryStorage storage) {
        this(
                storage.lobbies(),
                storage.heroes(),
                storage.players(),
                storage.activeGames(),
                storage.authentication(),
                new GameCreatorAdapter(new DepotsMemoire())
        );
    }

    public LobbyInstaller(
            LobbyRepository lobbies,
            HeroCatalog heroes,
            PlayerDirectory players,
            ActiveGames activeGames,
            Authentication authentication,
            GameCreator games
    ) {
        this.lobbies = lobbies;
        this.heroes = heroes;
        this.players = players;
        this.activeGames = activeGames;
        this.authentication = authentication;
        this.games = games;
    }

    public ResourceConfig install(ResourceConfig config) {
        return install(config, null);
    }

    public ResourceConfig install(
            ResourceConfig config,
            StartFreeForAllUseCase startFreeForAll
    ) {
        LobbyOutputAssembler assembler =
                new LobbyOutputAssembler(players);

        CreateLobbyUseCase createLobby =
                new CreateLobbyUseCase(lobbies, assembler);

        SelectHeroUseCase selectHero =
                new SelectHeroUseCase(
                        lobbies,
                        heroes,
                        activeGames,
                        assembler
                );

        JoinLobbyUseCase joinLobby =
                new JoinLobbyUseCase(
                        lobbies,
                        players,
                        assembler
                );

        LeaveLobbyUseCase leaveLobby =
                new LeaveLobbyUseCase(lobbies);

        ListLobbiesUseCase listLobbies =
                new ListLobbiesUseCase(lobbies);

        GetLobbyUseCase getLobby =
                new GetLobbyUseCase(lobbies, assembler);

        StartGameUseCase startGame =
                new StartGameUseCase(
                        lobbies,
                        activeGames,
                        games
                );

        config.register(JacksonFeature.withoutExceptionMappers());

        LobbyResource resource = new LobbyResource(
                authentication,
                createLobby,
                selectHero,
                joinLobby,
                leaveLobby,
                listLobbies,
                getLobby,
                startGame
        );

        resource.configureFreeForAll(startFreeForAll);

        config.register(resource);

        config.register(new DomainExceptionMapper());
        config.register(new ValidationExceptionMapper());
        config.register(new MalformedJsonExceptionMapper());
        config.register(new UnexpectedExceptionMapper());

        return config;
    }
}