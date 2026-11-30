package com.rpg.lobby.domain;

import com.rpg.lobby.domain.exception.DejaMembreException;
import com.rpg.lobby.domain.exception.LobbyPleinException;
import com.rpg.lobby.domain.exception.PartieDejaDemarreeException;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static com.rpg.lobby.fixtures.LobbyFixtures.*;

class LobbyTest {
    @Test
    void creation_nouveauLobby_estOuvertEtSonCreateurEstHote() {
        Lobby lobby = aLobbyWithHost();

        assertThat(lobby.getEtat()).isEqualTo(EtatLobby.OUVERT);
        assertThat(lobby.getHostId()).isEqualTo(HOST_ID);
    }

    @Test
    void rejoindre_joueurSupplementaire_avantLaLimite_estAccepte() {
        Lobby lobby = aLobbyWithHost();

        lobby.rejoindre(FIRST_MEMBER_ID);

        assertThat(lobby.getJoueursPresents()).contains(FIRST_MEMBER_ID);
        assertThat(lobby.getNombrePlacesDisponibles()).isEqualTo(Lobby.CAPACITE_MAX - 2);
    }

    @Test
    void rejoindre_quatriemeJoueur_estAccepte() {
        Lobby lobby = aLobbyWithFourPlayers();

        assertThat(lobby.getJoueursPresents()).hasSize(Lobby.CAPACITE_MAX);
        assertThat(lobby.estPlein()).isTrue();
    }

    @Test
    void rejoindre_cinquiemeJoueur_estRefuse() {
        Lobby lobby = aLobbyWithFourPlayers();

        assertThrows(LobbyPleinException.class, () -> lobby.rejoindre(OTHER_PLAYER_ID));

        assertThat(lobby.getJoueursPresents()).hasSize(Lobby.CAPACITE_MAX);
    }

    @Test
    void rejoindre_membreExistant_estRefuse() {
        Lobby lobby = aLobbyWithHost();

        assertThrows(DejaMembreException.class, () -> lobby.rejoindre(HOST_ID));

        assertThat(lobby.getJoueursPresents()).hasSize(INITIAL_PLAYER_COUNT);
    }

    @Test
    void rejoindre_lobbyDontLaPartieEstDemarree_estRefuse() {
        Lobby lobby = aLobbyWithHost();
        lobby.demarrerPartie();

        assertThrows(PartieDejaDemarreeException.class, () -> lobby.rejoindre(FIRST_MEMBER_ID));

        assertThat(lobby.getJoueursPresents()).hasSize(INITIAL_PLAYER_COUNT);
    }


}
