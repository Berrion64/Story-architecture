package epic.lobby.api;

import epic.lobby.application.Authentication;
import epic.lobby.application.GameOutput;
import epic.lobby.application.LaunchGameUseCase;
import epic.lobby.domain.PlayerId;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyGameResource {
    private final Authentication authentication;
    private final LaunchGameUseCase launchGame;

    public LobbyGameResource(Authentication authentication, LaunchGameUseCase launchGame) {
        this.authentication = authentication;
        this.launchGame = launchGame;
    }

    @POST
    @Path("/{lobbyId}/game")
    public Response launch(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                           @PathParam("lobbyId") String lobbyId) {
        PlayerId caller = authentication.identify(authorization);
        GameOutput game = launchGame.execute(GameMapper.toCommand(lobbyId, caller));
        return Response.created(GameMapper.locationOf(game)).entity(GameMapper.toResponse(game)).build();
    }
}
