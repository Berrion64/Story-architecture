package com.rpg.lobby.domain.exception;

public class LobbyPleinException extends ActionImpossibleException {
    public LobbyPleinException() {
        super("Le lobby est plein.");
    }
}
