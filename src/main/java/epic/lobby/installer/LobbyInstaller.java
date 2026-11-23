package epic.lobby.installer;

import epic.lobby.api.DomainExceptionMapper;
import epic.lobby.api.LobbyGameResource;
import epic.lobby.api.UnexpectedExceptionMapper;
import epic.lobby.application.LaunchGameUseCase;
import epic.lobby.infrastructure.InMemoryStorage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

public class LobbyInstaller {
    private final InMemoryStorage storage;

    public LobbyInstaller(InMemoryStorage storage) {
        this.storage = storage;
    }

    public ResourceConfig install(ResourceConfig config) {
        LaunchGameUseCase launchGame = new LaunchGameUseCase(storage.lobbies(), storage.games(), storage.eventLog());

        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(new LobbyGameResource(storage.authentication(), launchGame));
        config.register(new DomainExceptionMapper());
        config.register(new UnexpectedExceptionMapper());
        return config;
    }
}
