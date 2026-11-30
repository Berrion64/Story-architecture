package com.rpg.lobby.api;

import com.rpg.lobby.api.dto.ErrorResponse;
import com.rpg.lobby.application.AlreadyInAnotherLobbyException;
import com.rpg.lobby.application.LobbyApplicationException;
import com.rpg.lobby.application.LobbyNotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class LobbyApplicationExceptionMapper implements ExceptionMapper<LobbyApplicationException> {
    @Override
    public Response toResponse(LobbyApplicationException exception) {
        if (exception instanceof LobbyNotFoundException) {
            return response(404, "LOBBY_NOT_FOUND", exception.getMessage());
        }
        if (exception instanceof AlreadyInAnotherLobbyException) {
            return response(409, "ALREADY_IN_LOBBY", exception.getMessage());
        }
        return response(500, "INTERNAL_ERROR", "Une erreur inattendue est survenue.");
    }

    private Response response(int status, String error, String description) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(error, description))
                .build();
    }
}
