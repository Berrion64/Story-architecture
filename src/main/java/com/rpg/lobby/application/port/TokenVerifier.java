package com.rpg.lobby.application.port;

import java.util.Optional;

public interface TokenVerifier {
    Optional<String> joueurPourJeton(String token);
}
