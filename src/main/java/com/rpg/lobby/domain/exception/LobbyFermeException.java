package com.rpg.lobby.domain.exception;

public class LobbyFermeException extends ActionImpossibleException {
    public LobbyFermeException() {
        super("Le lobby est fermé.");
    }
}
