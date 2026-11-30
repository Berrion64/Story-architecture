package com.rpg.lobby.application;

public abstract class LobbyApplicationException extends RuntimeException {
    protected LobbyApplicationException(String message) {
        super(message);
    }
}
