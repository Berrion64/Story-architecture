package epic.lobby.api;

import epic.lobby.domain.LobbyClosedException;
import epic.lobby.application.ActingForAnotherPlayerException;
import epic.lobby.application.NotAuthenticatedException;
import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.DomainException;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.HeroInGameException;
import epic.lobby.domain.HeroNotFoundException;
import epic.lobby.domain.HeroNotOwnedException;
import epic.lobby.domain.InvalidHeroNameException;
import epic.lobby.domain.InvalidIdentifierException;
import epic.lobby.domain.InvalidLobbyException;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.PlayerNotFoundException;
import epic.lobby.domain.PlayerNotInLobbyException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import epic.lobby.domain.AlreadyMemberException;
import epic.lobby.domain.LobbyFullException;
import epic.lobby.domain.NotHostException;
import epic.lobby.domain.PlayersNotReadyException;

import java.util.Map;

public class DomainExceptionMapper implements ExceptionMapper<DomainException> {
    private static final ApiError RULE_VIOLATED = new ApiError(UnprocessableStatus.UNPROCESSABLE_CONTENT, "RULE_VIOLATED");

    private static final Map<Class<? extends DomainException>, ApiError> ERRORS = Map.ofEntries(
            Map.entry(InvalidHeroNameException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidIdentifierException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidLobbyException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(NotAuthenticatedException.class, new ApiError(Status.UNAUTHORIZED, "NOT_AUTHENTICATED")),
            Map.entry(ActingForAnotherPlayerException.class, new ApiError(Status.FORBIDDEN, "FORBIDDEN")),
            Map.entry(HeroNotOwnedException.class, new ApiError(Status.FORBIDDEN, "FORBIDDEN")),
            Map.entry(LobbyNotFoundException.class, new ApiError(Status.NOT_FOUND, "LOBBY_NOT_FOUND")),
            Map.entry(HeroNotFoundException.class, new ApiError(Status.NOT_FOUND, "HERO_NOT_FOUND")),
            Map.entry(PlayerNotInLobbyException.class, new ApiError(Status.NOT_FOUND, "PLAYER_NOT_IN_LOBBY")),
            Map.entry(PlayerNotFoundException.class, new ApiError(Status.NOT_FOUND, "PLAYER_NOT_FOUND")),
            Map.entry(HeroInGameException.class, new ApiError(Status.CONFLICT, "HERO_IN_GAME")),
            Map.entry(AlreadyInLobbyException.class, new ApiError(Status.CONFLICT, "ALREADY_IN_LOBBY")),
            Map.entry(
                    LobbyClosedException.class,
                    new ApiError(Status.CONFLICT, "LOBBY_CLOSED")
            ),
            Map.entry(
                    NotHostException.class,
                    new ApiError(Status.FORBIDDEN, "NOT_HOST")
            ),
            Map.entry(
                    PlayersNotReadyException.class,
                    new ApiError(Status.CONFLICT, "PLAYERS_NOT_READY")
            ),

            Map.entry(
                    AlreadyMemberException.class,
                    new ApiError(Status.CONFLICT, "ALREADY_MEMBER")
            ),
            Map.entry(
                    LobbyFullException.class,
                    new ApiError(Status.CONFLICT, "LOBBY_FULL")
            ),
            Map.entry(GameAlreadyStartedException.class, new ApiError(Status.CONFLICT, "GAME_ALREADY_STARTED")));

    @Override
    public Response toResponse(DomainException exception) {
        return ERRORS.getOrDefault(exception.getClass(), RULE_VIOLATED).toResponse(exception.getMessage());
    }
}
