package com.rpg.lobby.domain;

import com.rpg.lobby.domain.exception.PartieDejaDemarreeException;
import com.rpg.lobby.domain.exception.JoueurPasMembreException;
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
    void quitter_membreAvecUnHeros_libereLaPlaceEtRetireSonHeros() {
        Lobby lobby = aLobbyWithHost();
        lobby.rejoindre(FIRST_MEMBER_ID);
        lobby.selectionnerHeros(FIRST_MEMBER_ID, aHero());

        lobby.quitter(FIRST_MEMBER_ID);

        assertThat(lobby.getJoueursPresents()).doesNotContain(FIRST_MEMBER_ID);
        assertThat(lobby.getSelectionsParJoueur()).doesNotContainKey(FIRST_MEMBER_ID);
        assertThat(lobby.getNombrePlacesDisponibles()).isEqualTo(3);
    }

    @Test
    void quitter_hoteTransfereLeRoleAuMembreArriveLePlusTot() {
        Lobby lobby = aLobbyWithFourPlayers();

        lobby.quitter(HOST_ID);

        assertThat(lobby.getHostId()).isEqualTo(FIRST_MEMBER_ID);
        assertThat(lobby.getJoueursPresents().getFirst()).isEqualTo(FIRST_MEMBER_ID);
    }

    @Test
    void quitter_dernierMembreFermeLeLobby() {
        Lobby lobby = aLobbyWithHost();

        lobby.quitter(HOST_ID);

        assertThat(lobby.getEtat()).isEqualTo(EtatLobby.FERME);
        assertThat(lobby.getHostId()).isNull();
    }

    @Test
    void quitter_joueurAbsent_estRefuse() {
        Lobby lobby = aLobbyWithHost();

        assertThrows(JoueurPasMembreException.class, () -> lobby.quitter(OTHER_PLAYER_ID));

        assertThat(lobby.getJoueursPresents()).hasSize(INITIAL_PLAYER_COUNT);
    }

    @Test
    void quitter_apresLeLancement_estRefuse() {
        Lobby lobby = aLobbyWithHost();
        lobby.demarrerPartie();

        assertThrows(PartieDejaDemarreeException.class, () -> lobby.quitter(HOST_ID));

        assertThat(lobby.getJoueursPresents()).contains(HOST_ID);
    }
}
