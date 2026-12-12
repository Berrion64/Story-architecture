package epic.lobby.api;

import epic.lobby.application.Authentication;
import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.ListJoinableLobbiesUseCase;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LobbyResource {
    private final Authentication authentication;
    private final ListJoinableLobbiesUseCase listJoinableLobbies;
    private final GetLobbyUseCase getLobby;
    private final SelectHeroUseCase selectHero;

    public LobbyResource(Authentication authentication, ListJoinableLobbiesUseCase listJoinableLobbies,
                         GetLobbyUseCase getLobby, SelectHeroUseCase selectHero) {
        this.authentication = authentication;
        this.listJoinableLobbies = listJoinableLobbies;
        this.getLobby = getLobby;
        this.selectHero = selectHero;
    }

    @GET
    public Response listJoinableLobbies(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization) {
        authentication.identify(authorization);
        return Response.ok(listJoinableLobbies.execute().stream().map(LobbyMapper::toResponse).toList()).build();
    }

    @GET
    @Path("/{lobbyId}")
    public Response getLobby(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                             @PathParam("lobbyId") String lobbyId) {
        authentication.identify(authorization);
        return Response.ok(LobbyMapper.toResponse(getLobby.execute(new LobbyId(lobbyId)))).build();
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
