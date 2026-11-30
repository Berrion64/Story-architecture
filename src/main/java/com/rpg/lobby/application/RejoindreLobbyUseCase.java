package com.rpg.lobby.application;

import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;

public class RejoindreLobbyUseCase {
    private final LobbyRepository lobbyRepository;

    public RejoindreLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public Lobby execute(String joueurId, String lobbyId) {
        Lobby lobby = lobbyRepository.trouverParId(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));
        if (lobbyRepository.joueurDansUnAutreLobbyOuvert(joueurId, lobbyId)) {
            throw new AlreadyInAnotherLobbyException();
        }
        lobby.rejoindre(joueurId);
        lobbyRepository.sauvegarder(lobby);
        return lobby;
    }
}
