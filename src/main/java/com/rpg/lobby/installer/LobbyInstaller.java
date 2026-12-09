package com.rpg.lobby.installer;

import com.rpg.lobby.api.BadRequestExceptionMapper;
import com.rpg.lobby.api.LobbyApplicationExceptionMapper;
import com.rpg.lobby.api.LobbyExceptionMapper;
import com.rpg.lobby.api.LobbyPlayersResource;
import com.rpg.lobby.api.UnexpectedExceptionMapper;
import com.rpg.lobby.api.mapper.LobbyResponseMapper;
import com.rpg.lobby.api.security.BearerAuthenticationFilter;
import com.rpg.lobby.application.RejoindreLobbyUseCase;
import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;
import com.rpg.lobby.infrastructure.InMemoryLobbyRepository;
import com.rpg.lobby.infrastructure.InMemoryPlayerDirectory;
import com.rpg.lobby.infrastructure.InMemoryTokenVerifier;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.hk2.utilities.binding.AbstractBinder;

public class LobbyInstaller {
    public ResourceConfig install() {
        LobbyRepository lobbyRepository = new InMemoryLobbyRepository();
        InMemoryPlayerDirectory playerDirectory = new InMemoryPlayerDirectory();
        InMemoryTokenVerifier tokenVerifier = new InMemoryTokenVerifier();

        playerDirectory.enregistrer("p-7f3a", "Aria");
        playerDirectory.enregistrer("p-91bc", "Bram");
        playerDirectory.enregistrer("p-c204", "Mira");
        playerDirectory.enregistrer("p-d555", "Kael");

        tokenVerifier.enregistrer("demo-token-p-7f3a", "p-7f3a");
        tokenVerifier.enregistrer("demo-token-p-91bc", "p-91bc");
        tokenVerifier.enregistrer("demo-token-p-c204", "p-c204");
        tokenVerifier.enregistrer("demo-token-p-d555", "p-d555");

        Lobby lobbyDemo = new Lobby("l-12", "p-7f3a");
        lobbyRepository.sauvegarder(lobbyDemo);

        RejoindreLobbyUseCase rejoindreLobby = new RejoindreLobbyUseCase(lobbyRepository);
        LobbyResponseMapper responseMapper = new LobbyResponseMapper(playerDirectory);

        ResourceConfig config = new ResourceConfig();

        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(rejoindreLobby).to(RejoindreLobbyUseCase.class);
                bind(responseMapper).to(LobbyResponseMapper.class);
            }
        });

        config.register(LobbyPlayersResource.class);

        config.register(new BearerAuthenticationFilter(tokenVerifier));
        config.register(new LobbyExceptionMapper());
        config.register(new LobbyApplicationExceptionMapper());
        config.register(new BadRequestExceptionMapper());
        config.register(new UnexpectedExceptionMapper());
        config.register(JacksonFeature.class);

        return config;
    }
}
