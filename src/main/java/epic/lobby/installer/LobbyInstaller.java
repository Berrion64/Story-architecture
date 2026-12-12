package epic.lobby.installer;

import epic.lobby.api.DomainExceptionMapper;
import epic.lobby.api.LobbyResource;
import epic.lobby.api.MalformedJsonExceptionMapper;
import epic.lobby.api.UnexpectedExceptionMapper;
import epic.lobby.api.ValidationExceptionMapper;
import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.ListJoinableLobbiesUseCase;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.infrastructure.InMemoryStorage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

public class LobbyInstaller {
    private final InMemoryStorage storage;

    public LobbyInstaller(InMemoryStorage storage) {
        this.storage = storage;
    }

    public ResourceConfig install(ResourceConfig config) {
        LobbyOutputAssembler assembler = new LobbyOutputAssembler(storage.players());
        ListJoinableLobbiesUseCase listJoinableLobbies = new ListJoinableLobbiesUseCase(storage.lobbies());
        GetLobbyUseCase getLobby = new GetLobbyUseCase(storage.lobbies(), assembler);
        SelectHeroUseCase selectHero =
                new SelectHeroUseCase(storage.lobbies(), storage.heroes(), storage.activeGames(), assembler);

        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(new LobbyResource(storage.authentication(), listJoinableLobbies, getLobby, selectHero));
        config.register(new DomainExceptionMapper());
        config.register(new ValidationExceptionMapper());
        config.register(new MalformedJsonExceptionMapper());
        config.register(new UnexpectedExceptionMapper());
        return config;
    }
}
