package com.rpg.lobby.application;

public class AlreadyInAnotherLobbyException extends LobbyApplicationException {
    public AlreadyInAnotherLobbyException() {
        super("Le joueur est déjà membre d’un autre lobby ouvert.");
    }
}
