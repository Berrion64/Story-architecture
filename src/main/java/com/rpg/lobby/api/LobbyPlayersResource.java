package com.rpg.lobby.api;

import com.rpg.lobby.application.QuitterLobbyUseCase;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/lobbies/{lobbyId}/players")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyPlayersResource {
    private final QuitterLobbyUseCase quitterLobby;

    public LobbyPlayersResource(QuitterLobbyUseCase quitterLobby) {
        this.quitterLobby = quitterLobby;
    }

    @DELETE
    @Path("/{playerId}")
    public Response quitter(
            @PathParam("lobbyId") String lobbyId,
            @PathParam("playerId") String playerId,
            @Context SecurityContext securityContext
    ) {
        String authenticatedPlayerId = securityContext.getUserPrincipal().getName();
        quitterLobby.execute(authenticatedPlayerId, lobbyId, playerId);
        return Response.noContent().build();
    }
}
