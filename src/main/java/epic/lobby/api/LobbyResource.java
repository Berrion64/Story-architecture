package epic.lobby.api;

import epic.lobby.application.Authentication;
import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.JoinLobbyUseCase;
import epic.lobby.application.LeaveLobbyUseCase;
import epic.lobby.application.ListLobbiesUseCase;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import epic.lobby.application.StartFreeForAllUseCase;
import epic.game.api.GameResponseMapper;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.UriBuilder;
import epic.lobby.application.StartGameUseCase;

import java.util.List;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyResource {

    private StartFreeForAllUseCase startFreeForAll;
    private final StartGameUseCase startGame;
    private final Authentication authentication;
    private final CreateLobbyUseCase createLobby;
    private final SelectHeroUseCase selectHero;
    private final JoinLobbyUseCase joinLobby;
    private final LeaveLobbyUseCase leaveLobby;
    private final ListLobbiesUseCase listLobbies;
    private final GetLobbyUseCase getLobby;

    public LobbyResource(
            Authentication authentication,
            CreateLobbyUseCase createLobby,
            SelectHeroUseCase selectHero,
            JoinLobbyUseCase joinLobby,
            LeaveLobbyUseCase leaveLobby,
            ListLobbiesUseCase listLobbies,
            GetLobbyUseCase getLobby,
            StartGameUseCase startGame
    ) {
        this.authentication = authentication;
        this.createLobby = createLobby;
        this.selectHero = selectHero;
        this.joinLobby = joinLobby;
        this.leaveLobby = leaveLobby;
        this.listLobbies = listLobbies;
        this.getLobby = getLobby;
        this.startGame = startGame;
    }

    public void configureFreeForAll(
            StartFreeForAllUseCase startFreeForAll
    ) {
        this.startFreeForAll = startFreeForAll;
    }

    @POST
    public Response createLobby(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization
    ) {
        PlayerId host = authentication.identify(authorization);

        LobbyResponse lobby = LobbyMapper.toResponse(
                createLobby.execute(host)
        );

        return Response.created(
                UriBuilder.fromPath("/lobbies/{lobbyId}")
                        .build(lobby.id())
        ).entity(lobby).build();
    }

    @GET
    public List<LobbySummaryResponse> listLobbies(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization
    ) {
        authentication.identify(authorization);

        return listLobbies.execute().stream()
                .map(LobbyMapper::toSummaryResponse)
                .toList();
    }

    @GET
    @Path("/{lobbyId}")
    public LobbyResponse getLobby(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization,
            @PathParam("lobbyId") String lobbyId
    ) {
        authentication.identify(authorization);

        return LobbyMapper.toResponse(
                getLobby.execute(new LobbyId(lobbyId))
        );
    }

    @POST
    @Path("/{lobbyId}/players")
    public Response joinLobby(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization,
            @PathParam("lobbyId") String lobbyId
    ) {
        PlayerId player = authentication.identify(authorization);

        LobbyResponse lobby = LobbyMapper.toResponse(
                joinLobby.execute(new LobbyId(lobbyId), player)
        );

        return Response.created(
                UriBuilder.fromPath(
                        "/lobbies/{lobbyId}/players/{playerId}"
                ).build(lobbyId, player.value())
        ).entity(lobby).build();
    }

    @DELETE
    @Path("/{lobbyId}/players/{playerId}")
    public Response leaveLobby(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization,
            @PathParam("lobbyId") String lobbyId,
            @PathParam("playerId") String playerId
    ) {
        PlayerId caller = authentication.identify(authorization);

        leaveLobby.execute(
                new LobbyId(lobbyId),
                caller,
                new PlayerId(playerId)
        );

        return Response.noContent().build();
    }

    @PUT
    @Path("/{lobbyId}/players/{playerId}/hero")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response selectHero(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization,
            @PathParam("lobbyId") String lobbyId,
            @PathParam("playerId") String playerId,
            @NotNull @Valid SelectHeroRequest request
    ) {
        PlayerId caller = authentication.identify(authorization);

        LobbyResponse lobby = LobbyMapper.toResponse(
                selectHero.execute(
                        LobbyMapper.toCommand(
                                lobbyId,
                                caller,
                                playerId,
                                request
                        )
                )
        );

        return Response.ok(lobby).build();
    }

    @POST
    @Path("/{lobbyId}/game")
    public Response startGame(
            @HeaderParam(HttpHeaders.AUTHORIZATION)
            String authorization,
            @PathParam("lobbyId") String lobbyId,
            @DefaultValue("COOPERATIVE")
            @QueryParam("mode") String mode
    ) {
        PlayerId caller = authentication.identify(authorization);

        if ("FREE_FOR_ALL".equals(mode)) {
            if (startFreeForAll == null) {
                throw new BadRequestException("Game mode unavailable");
            }

            var game = startFreeForAll.execute(
                    new LobbyId(lobbyId),
                    caller
            );

            return Response.created(
                            UriBuilder.fromPath("/games/{gameId}")
                                    .build(game.id())
                    ).entity(new GameResponseMapper().toResponse(game).toString())
                    .build();
        }

        if (!"COOPERATIVE".equals(mode)) {
            throw new BadRequestException("Invalid game mode");
        }

        StartedGameResponse game = LobbyMapper.toGameResponse(
                startGame.execute(new LobbyId(lobbyId), caller)
        );

        return Response.created(
                UriBuilder.fromPath("/games/{gameId}")
                        .build(game.id())
        ).entity(game).build();
    }
}