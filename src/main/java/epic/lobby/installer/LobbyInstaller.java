package epic.lobby.installer;

import epic.lobby.api.DomainExceptionMapper;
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

public class LobbyInstaller {

    private final LobbyRepository lobbies;
    private final HeroCatalog heroes;
    private final PlayerDirectory players;
    private final ActiveGames activeGames;
    private final Authentication authentication;

    public LobbyInstaller(InMemoryStorage storage) {
        this(
                storage.lobbies(),
                storage.heroes(),
                storage.players(),
                storage.activeGames(),
                storage.authentication()
        );
    }

    public LobbyInstaller(
            LobbyRepository lobbies,
            HeroCatalog heroes,
            PlayerDirectory players,
            ActiveGames activeGames,
            Authentication authentication
    ) {
        this.lobbies = lobbies;
        this.heroes = heroes;
        this.players = players;
        this.activeGames = activeGames;
        this.authentication = authentication;
    }

    public ResourceConfig install(ResourceConfig config) {
        LobbyOutputAssembler assembler =
                new LobbyOutputAssembler(players);

        CreateLobbyUseCase createLobby =
                new CreateLobbyUseCase(lobbies, assembler);

        SelectHeroUseCase selectHero =
                new SelectHeroUseCase(
                        lobbies, heroes, activeGames, assembler
                );

        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(new LobbyResource(
                authentication, createLobby, selectHero
        ));
        config.register(new DomainExceptionMapper());
        config.register(new ValidationExceptionMapper());
        config.register(new MalformedJsonExceptionMapper());
        config.register(new UnexpectedExceptionMapper());

        return config;
    }
}