package com.rpg.lobby.infrastructure;

import com.rpg.lobby.application.port.PlayerDirectory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlayerDirectory implements PlayerDirectory {
    private final Map<String, String> pseudonymes = new ConcurrentHashMap<>();

    public void enregistrer(String playerId, String pseudonyme) {
        pseudonymes.put(playerId, pseudonyme);
    }

    @Override
    public String pseudonymePour(String playerId) {
        String pseudonyme = pseudonymes.get(playerId);
        if (pseudonyme == null) {
            throw new IllegalStateException("Aucun pseudonyme enregistré pour le joueur " + playerId);
        }
        return pseudonyme;
    }
}
