package com.rpg.lobby.api;

import com.rpg.lobby.api.security.PlayerSecurityContext;
import com.rpg.lobby.application.QuitterLobbyUseCase;
import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;
import com.rpg.lobby.infrastructure.InMemoryLobbyRepository;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.lobby.fixtures.LobbyFixtures.*;

class LobbyPlayersResourceTest {
    private LobbyPlayersResource resource;

    @BeforeEach
    void setUp() {
        LobbyRepository repository = new InMemoryLobbyRepository();
        Lobby lobby = aLobbyWithHost();
        lobby.rejoindre(FIRST_MEMBER_ID);
        repository.sauvegarder(lobby);
        resource = new LobbyPlayersResource(new QuitterLobbyUseCase(repository));
    }

    @Test
    void deletePlayer_quitteLeJoueur_etRetourne204SansCorps() {
        Response response = resource.quitter(
                LOBBY_ID,
                FIRST_MEMBER_ID,
                new PlayerSecurityContext(FIRST_MEMBER_ID, false)
        );

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(response.getEntity()).isNull();
    }
}
