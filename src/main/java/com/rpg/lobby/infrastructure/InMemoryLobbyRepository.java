package com.rpg.lobby.infrastructure;

import com.rpg.lobby.domain.Lobby;
import com.rpg.lobby.domain.repository.LobbyRepository;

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
    public void sauvegarder(Lobby lobby) {
        lobbies.put(lobby.getId(), lobby);
    }
}
