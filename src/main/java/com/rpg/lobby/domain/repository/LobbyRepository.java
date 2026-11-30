package com.rpg.lobby.domain.repository;

import com.rpg.lobby.domain.Lobby;

import java.util.List;
import java.util.Optional;

public interface LobbyRepository {
    Optional<Lobby> trouverParId(String lobbyId);
    boolean joueurDansUnAutreLobbyOuvert(String joueurId, String lobbyId);
    List<Lobby> listerOuverts();
    void sauvegarder(Lobby lobby);
}
