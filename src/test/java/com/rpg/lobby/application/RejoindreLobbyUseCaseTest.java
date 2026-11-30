package com.rpg.lobby.application;

import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.exception.DejaMembreException;
import com.rpg.lobby.domain.exception.LobbyPleinException;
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
import static org.mockito.Mockito.when;

class RejoindreLobbyUseCaseTest {
    private LobbyRepository repository;
    private RejoindreLobbyUseCase useCase;
    private Lobby lobby;

    @BeforeEach
    void setUp() {
        repository = mock(LobbyRepository.class);
        useCase = new RejoindreLobbyUseCase(repository);
        lobby = aLobbyWithHost();
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.of(lobby));
        when(repository.joueurDansUnAutreLobbyOuvert(FIRST_MEMBER_ID, LOBBY_ID)).thenReturn(false);
    }

    @Test
    void execute_lobbyOuvertAvecPlace_libereAccesEtSauvegarde() {
        Lobby resultat = useCase.execute(FIRST_MEMBER_ID, LOBBY_ID);

        assertThat(resultat.getJoueursPresents()).contains(FIRST_MEMBER_ID);
        verify(repository).sauvegarder(lobby);
    }

    @Test
    void execute_lobbyInexistant_declencheUneErreurSansSauvegarder() {
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.empty());

        assertThrows(LobbyNotFoundException.class, () -> useCase.execute(FIRST_MEMBER_ID, LOBBY_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_joueurDejaDansUnAutreLobby_declencheUneErreurSansSauvegarder() {
        when(repository.joueurDansUnAutreLobbyOuvert(FIRST_MEMBER_ID, LOBBY_ID)).thenReturn(true);

        assertThrows(AlreadyInAnotherLobbyException.class, () -> useCase.execute(FIRST_MEMBER_ID, LOBBY_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_joueurDejaMembreDuLobby_declencheUneErreurSansSauvegarder() {
        assertThrows(DejaMembreException.class, () -> useCase.execute(HOST_ID, LOBBY_ID));

        verify(repository, never()).sauvegarder(lobby);
    }

    @Test
    void execute_lobbyPlein_declencheUneErreurSansSauvegarder() {
        Lobby lobbyPlein = aLobbyWithFourPlayers();
        when(repository.trouverParId(LOBBY_ID)).thenReturn(Optional.of(lobbyPlein));
        when(repository.joueurDansUnAutreLobbyOuvert(OTHER_PLAYER_ID, LOBBY_ID)).thenReturn(false);

        assertThrows(LobbyPleinException.class, () -> useCase.execute(OTHER_PLAYER_ID, LOBBY_ID));

        verify(repository, never()).sauvegarder(lobbyPlein);
    }

    @Test
    void execute_partieDejaDemarree_declencheUneErreurSansSauvegarder() {
        lobby.demarrerPartie();

        assertThrows(PartieDejaDemarreeException.class, () -> useCase.execute(FIRST_MEMBER_ID, LOBBY_ID));

        verify(repository, never()).sauvegarder(lobby);
    }
}
