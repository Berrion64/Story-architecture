package com.rpg.lobby.application;

import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;

public class QuitterLobbyUseCase {
    private final LobbyRepository lobbyRepository;

    public QuitterLobbyUseCase(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public void execute(String joueurAuthentifieId, String lobbyId, String joueurCibleId) {
        if (joueurAuthentifieId == null || !joueurAuthentifieId.equals(joueurCibleId)) {
            throw new ForbiddenActionException();
        }
        Lobby lobby = lobbyRepository.trouverParId(lobbyId)
                .orElseThrow(() -> new LobbyNotFoundException(lobbyId));
        lobby.quitter(joueurAuthentifieId);
        lobbyRepository.sauvegarder(lobby);
    }
}
