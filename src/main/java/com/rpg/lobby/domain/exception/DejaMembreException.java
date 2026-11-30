package com.rpg.lobby.domain.exception;

public class DejaMembreException extends ActionImpossibleException {
    public DejaMembreException() {
        super("Le joueur est déjà membre de ce lobby.");
    }
}
