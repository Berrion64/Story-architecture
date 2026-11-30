package com.rpg.lobby.domain.exception;

public class JoueurPasMembreException extends ActionImpossibleException {
    public JoueurPasMembreException() {
        super("Le joueur n’est pas membre de ce lobby.");
    }
}
