package epic.api.partie;

import epic.api.security.AuthenticationFilter;
import epic.application.partie.ConsulterPartie;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.player.identity.PlayerId;
import epic.game.api.GameResponseMapper;
import epic.game.application.GameOutputMapper;
import epic.game.application.GetGameQuery;
import epic.game.application.GetGameUseCase;
import epic.game.domain.GameId;
import epic.game.domain.GameRepository;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Objects;

@Path("/games/{gameId}")
@Produces(MediaType.APPLICATION_JSON)
public class PartieResource {

    private final ConsulterPartie consulter;
    private final GameRepository games;
    private final GetGameUseCase getGame;
    private final GameResponseMapper responseMapper;

    public PartieResource(ConsulterPartie consulter) {
        this(consulter, null);
    }

    public PartieResource(
            ConsulterPartie consulter,
            GameRepository games
    ) {
        this.consulter = Objects.requireNonNull(consulter);
        this.games = games;
        this.getGame = games == null
                ? null
                : new GetGameUseCase(
                games,
                new GameOutputMapper()
        );
        this.responseMapper = new GameResponseMapper();
    }

    @GET
    public Response consulter(
            @PathParam("gameId") String gameId,
            @Context ContainerRequestContext contexte
    ) {
        Object propriete = contexte.getProperty(
                AuthenticationFilter.AUTHENTICATED_PLAYER_ID
        );

        PlayerId joueurId =
                propriete instanceof PlayerId id ? id : null;

        if (joueurId == null) {
            throw new NotAuthenticatedException();
        }

        if (games != null
                && games.findById(new GameId(gameId)).isPresent()) {

            var output = getGame.execute(
                    new GetGameQuery(
                            gameId,
                            joueurId.toString()
                    )
            );

            return Response.ok(
                    responseMapper.toResponse(output).toString()
            ).build();
        }

        return Response.ok(
                PartieMapper.versReponse(
                        consulter.executer(gameId, joueurId)
                )
        ).build();
    }
}