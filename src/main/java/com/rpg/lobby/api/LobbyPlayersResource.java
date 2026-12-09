package com.rpg.lobby.api;

import com.rpg.lobby.api.mapper.LobbyResponseMapper;
import com.rpg.lobby.application.RejoindreLobbyUseCase;
import com.rpg.lobby.domain.Lobby;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.inject.Inject;

@Path("/lobbies/{lobbyId}/players")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyPlayersResource {
    private final RejoindreLobbyUseCase rejoindreLobby;
    private final LobbyResponseMapper responseMapper;

    @Inject
    public LobbyPlayersResource(RejoindreLobbyUseCase rejoindreLobby, LobbyResponseMapper responseMapper) {
        this.rejoindreLobby = rejoindreLobby;
        this.responseMapper = responseMapper;
    }

    @POST
    public Response rejoindre(@PathParam("lobbyId") String lobbyId, @Context SecurityContext securityContext) {
        String playerId = securityContext.getUserPrincipal().getName();
        Lobby lobby = rejoindreLobby.execute(playerId, lobbyId);
        var location = UriBuilder.fromPath("/lobbies/{lobbyId}/players/{playerId}").build(lobbyId, playerId);
        return Response.created(location).entity(responseMapper.toResponse(lobby)).build();
    }
}
