package com.rpg.lobby.application;

import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.exception.JoueurPasMembreException;
import com.rpg.lobby.domain.exception.PartieDejaDemarreeException;
import com.rpg.lobby.domain.repository.LobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static com.rpg.lobby.fixtures.LobbyFixtures.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class QuitterLobbyUseCaseTest {
    private LobbyRepository repository;
    private QuitterLobbyUseCase useCase;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        repository = mock(LobbyRepository.class);
        useCase = new QuitterLobbyUseCase(repository);
        lobby = aLobbyWithHost();
        lobby.rejoindre(FIRST_MEMBER_ID);
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.of(lobby));
    }

    @Test
    void execute_joueurQuitteSonLobby_supprimeLeMembreEtSauvegarde() {
        useCase.execute(FIRST_MEMBER_ID, LOBBY_ID, FIRST_MEMBER_ID);

        assertThat(lobby.getJoueursPresents()).doesNotContain(FIRST_MEMBER_ID);
        verify(repository).sauvegarder(lobby);
    }

    @Test
    void execute_joueurEssaieDeRetirerUnAutre_declencheForbiddenSansConsulterLeRepository() {
        assertThrows(ForbiddenActionException.class,
                () -> useCase.execute(HOST_ID, LOBBY_ID, FIRST_MEMBER_ID));

        verifyNoInteractions(repository);
    }

    @Test
    void execute_lobbyInexistant_declencheUneErreurSansSauvegarder() {
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.empty());

        assertThrows(LobbyNotFoundException.class,
                () -> useCase.execute(FIRST_MEMBER_ID, LOBBY_ID, FIRST_MEMBER_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_joueurAbsentDuLobby_declencheUneErreurSansSauvegarder() {
        assertThrows(JoueurPasMembreException.class,
                () -> useCase.execute(OTHER_PLAYER_ID, LOBBY_ID, OTHER_PLAYER_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_partieDejaDemarree_declencheUneErreurSansSauvegarder() {
        lobby.demarrerPartie();

        assertThrows(PartieDejaDemarreeException.class,
                () -> useCase.execute(FIRST_MEMBER_ID, LOBBY_ID, FIRST_MEMBER_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_dernierJoueurQuitte_leLobbyEstFermeEtSauvegarde() {
        Lobby lobbySeul = aLobbyWithHost();
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.of(lobbySeul));

        useCase.execute(HOST_ID, LOBBY_ID, HOST_ID);

        assertThat(lobbySeul.getEtat().name()).isEqualTo("FERME");
        verify(repository).sauvegarder(lobbySeul);
    }
}
