package com.rpg.lobby.application;

public class LobbyNotFoundException extends LobbyApplicationException {
    public LobbyNotFoundException(String lobbyId) {
        super("Le lobby " + lobbyId + " est introuvable.");
    }
}
