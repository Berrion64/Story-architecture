package com.rpg.lobby.infrastructure;

import com.rpg.lobby.application.port.TokenVerifier;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTokenVerifier implements TokenVerifier {
    private final Map<String, String> joueursParJeton = new ConcurrentHashMap<>();

    public void enregistrer(String token, String playerId) {
        joueursParJeton.put(token, playerId);
    }

    @Override
    public Optional<String> joueurPourJeton(String token) {
        return Optional.ofNullable(joueursParJeton.get(token));
    }
}
