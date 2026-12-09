package com.rpg.lobby.application;

public class ForbiddenActionException extends LobbyApplicationException {
    public ForbiddenActionException() {
        super("Vous ne pouvez effectuer cette action que sur votre propre joueur.");
    }
}
