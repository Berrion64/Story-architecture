package com.rpg.lobby.api;

import com.rpg.lobby.api.dto.LobbyResponse;
import com.rpg.lobby.api.mapper.LobbyResponseMapper;
import com.rpg.lobby.api.security.PlayerSecurityContext;
import com.rpg.lobby.application.RejoindreLobbyUseCase;
import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;
import com.rpg.lobby.infrastructure.InMemoryLobbyRepository;
import com.rpg.lobby.infrastructure.InMemoryPlayerDirectory;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.lobby.fixtures.LobbyFixtures.*;

class LobbyPlayersResourceTest {
    private LobbyRepository repository;
    private LobbyPlayersResource resource;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLobbyRepository();
        Lobby lobby = aLobbyWithHost();
        repository.sauvegarder(lobby);

        InMemoryPlayerDirectory playerDirectory = new InMemoryPlayerDirectory();
        playerDirectory.enregistrer(HOST_ID, "Aria");
        playerDirectory.enregistrer(FIRST_MEMBER_ID, "Bram");

        resource = new LobbyPlayersResource(
                new RejoindreLobbyUseCase(repository),
                new LobbyResponseMapper(playerDirectory)
        );
    }

    @Test
    void postPlayers_rejointLeJoueur_etRetourne201LocationEtRepresentation() {
        Response response = resource.rejoindre(LOBBY_ID, new PlayerSecurityContext(FIRST_MEMBER_ID, false));

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getLocation().getPath()).isEqualTo("/lobbies/" + LOBBY_ID + "/players/" + FIRST_MEMBER_ID);
        LobbyResponse body = (LobbyResponse) response.getEntity();
        assertThat(body.id()).isEqualTo(LOBBY_ID);
        assertThat(body.players()).hasSize(Lobby.CAPACITE_MAX - 2);
        assertThat(body.availableSeats()).isEqualTo(Lobby.CAPACITE_MAX - 2);
    }


}
