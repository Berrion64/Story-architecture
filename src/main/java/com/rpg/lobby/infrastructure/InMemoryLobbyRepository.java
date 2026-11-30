package com.rpg.lobby.infrastructure;

import com.rpg.lobby.domain.EtatLobby;
import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLobbyRepository implements LobbyRepository {
    private final Map<String, Lobby> lobbies = new ConcurrentHashMap<>();

    @Override
    public Optional<Lobby> trouverParId(String lobbyId) {
        return Optional.ofNullable(lobbies.get(lobbyId));
    }

    @Override
    public boolean joueurDansUnAutreLobbyOuvert(String joueurId, String lobbyId) {
        return lobbies.values().stream()
                .filter(lobby -> !lobby.getId().equals(lobbyId))
                .filter(lobby -> lobby.getEtat() == EtatLobby.OUVERT)
                .anyMatch(lobby -> lobby.getJoueursPresents().contains(joueurId));
    }

    @Override
    public List<Lobby> listerOuverts() {
        return lobbies.values().stream()
                .filter(lobby -> lobby.getEtat() == EtatLobby.OUVERT)
                .sorted(Comparator.comparing(Lobby::getId))
                .toList();
    }

    @Override
    public void sauvegarder(Lobby lobby) {
        lobbies.put(lobby.getId(), lobby);
    }
}
