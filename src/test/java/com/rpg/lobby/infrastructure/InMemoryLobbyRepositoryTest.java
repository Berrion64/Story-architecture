package com.rpg.lobby.infrastructure;

import com.rpg.lobby.domain.Lobby;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.lobby.fixtures.LobbyFixtures.aLobbyWithHost;

class InMemoryLobbyRepositoryTest {
    @Test
    void sauvegarder_puisTrouverParId_retourneLeLobby() {
        InMemoryLobbyRepository repository = new InMemoryLobbyRepository();
        Lobby lobby = aLobbyWithHost();

        repository.sauvegarder(lobby);

        assertThat(repository.trouverParId(lobby.getId())).hasValue(lobby);
    }
}
