package com.rpg.lobby.domain.exception;

public class PartieDejaDemarreeException extends ActionImpossibleException {
    public PartieDejaDemarreeException() {
        super("La partie a déjà été lancée.");
    }
}
