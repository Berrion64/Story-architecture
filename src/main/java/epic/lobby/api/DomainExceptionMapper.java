package epic.lobby.api;

import epic.lobby.application.NotAuthenticatedException;
import epic.lobby.domain.DomainException;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.InvalidGameException;
import epic.lobby.domain.InvalidHeroNameException;
import epic.lobby.domain.InvalidIdentifierException;
import epic.lobby.domain.InvalidLobbyException;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.NotHostException;
import epic.lobby.domain.PlayersNotReadyException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.Map;

public class DomainExceptionMapper implements ExceptionMapper<DomainException> {
    private static final ApiError RULE_VIOLATED = new ApiError(UnprocessableStatus.UNPROCESSABLE_CONTENT, "RULE_VIOLATED");

    private static final Map<Class<? extends DomainException>, ApiError> ERRORS = Map.ofEntries(
            Map.entry(InvalidHeroNameException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidIdentifierException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidLobbyException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidGameException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(NotAuthenticatedException.class, new ApiError(Status.UNAUTHORIZED, "NOT_AUTHENTICATED")),
            Map.entry(NotHostException.class, new ApiError(Status.FORBIDDEN, "NOT_HOST")),
            Map.entry(LobbyNotFoundException.class, new ApiError(Status.NOT_FOUND, "LOBBY_NOT_FOUND")),
            Map.entry(PlayersNotReadyException.class, new ApiError(Status.CONFLICT, "PLAYERS_NOT_READY")),
            Map.entry(GameAlreadyStartedException.class, new ApiError(Status.CONFLICT, "GAME_ALREADY_STARTED")));

    @Override
    public Response toResponse(DomainException exception) {
        return ERRORS.getOrDefault(exception.getClass(), RULE_VIOLATED).toResponse(exception.getMessage());
    }
}
