package epic.lobby.api;

import epic.lobby.application.Authentication;
import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.domain.PlayerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LobbyResource {
    private final Authentication authentication;
    private final CreateLobbyUseCase createLobby;
    private final SelectHeroUseCase selectHero;

    public LobbyResource(Authentication authentication, CreateLobbyUseCase createLobby, SelectHeroUseCase selectHero) {
        this.authentication = authentication;
        this.createLobby = createLobby;
        this.selectHero = selectHero;
    }

    @POST
    public Response createLobby(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        PlayerId host = authentication.identify(authorization);
        LobbyResponse lobby = LobbyMapper.toResponse(createLobby.execute(host));
        return Response.created(UriBuilder.fromPath("/lobbies/{lobbyId}").build(lobby.id())).entity(lobby).build();
    }

    @PUT
    @Path("/{lobbyId}/players/{playerId}/hero")
    public Response selectHero(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                               @PathParam("lobbyId") String lobbyId,
                               @PathParam("playerId") String playerId,
                               @NotNull @Valid SelectHeroRequest request) {
        PlayerId caller = authentication.identify(authorization);
        LobbyResponse lobby = LobbyMapper.toResponse(
                selectHero.execute(LobbyMapper.toCommand(lobbyId, caller, playerId, request)));
        return Response.ok(lobby).build();
    }
}
