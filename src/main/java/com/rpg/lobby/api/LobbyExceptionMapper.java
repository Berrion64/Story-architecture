package com.rpg.lobby.api;

import com.rpg.lobby.api.dto.ErrorResponse;
import com.rpg.lobby.domain.exception.DejaMembreException;
import com.rpg.lobby.domain.exception.JoueurPasMembreException;
import com.rpg.lobby.domain.exception.LobbyException;
import com.rpg.lobby.domain.exception.LobbyPleinException;
import com.rpg.lobby.domain.exception.PartieDejaDemarreeException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class LobbyExceptionMapper implements ExceptionMapper<LobbyException> {
    @Override
    public Response toResponse(LobbyException exception) {
        if (exception instanceof LobbyPleinException) {
            return response(409, "LOBBY_FULL", exception.getMessage());
        }
        if (exception instanceof DejaMembreException) {
            return response(409, "ALREADY_MEMBER", exception.getMessage());
        }
        if (exception instanceof PartieDejaDemarreeException) {
            return response(409, "GAME_ALREADY_STARTED", exception.getMessage());
        }
        if (exception instanceof JoueurPasMembreException) {
            return response(404, "PLAYER_NOT_IN_LOBBY", exception.getMessage());
        }
        return response(409, "LOBBY_ACTION_REFUSED", exception.getMessage());
    }

    private Response response(int status, String error, String description) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(error, description))
                .build();
    }
}
