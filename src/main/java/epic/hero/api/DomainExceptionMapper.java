package epic.hero.api;

import epic.hero.application.NotAuthenticatedException;
import epic.hero.domain.DomainException;
import epic.hero.domain.HeroNameTakenException;
import epic.hero.domain.HeroNotFoundException;
import epic.hero.domain.HeroNotOwnedException;
import epic.hero.domain.InvalidAbilityScoreException;
import epic.hero.domain.InvalidHeroNameException;
import epic.hero.domain.InvalidIdentifierException;
import epic.hero.domain.UnknownOptionException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.Map;

public class DomainExceptionMapper implements ExceptionMapper<DomainException> {
    private static final ApiError RULE_VIOLATED =
            new ApiError(UnprocessableStatus.UNPROCESSABLE_CONTENT, "RULE_VIOLATED");

    private static final Map<Class<? extends DomainException>, ApiError> ERRORS = Map.ofEntries(
            Map.entry(UnknownOptionException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(InvalidIdentifierException.class, new ApiError(Status.BAD_REQUEST, "INVALID_REQUEST")),
            Map.entry(NotAuthenticatedException.class, new ApiError(Status.UNAUTHORIZED, "NOT_AUTHENTICATED")),
            Map.entry(HeroNotOwnedException.class, new ApiError(Status.FORBIDDEN, "FORBIDDEN")),
            Map.entry(HeroNotFoundException.class, new ApiError(Status.NOT_FOUND, "HERO_NOT_FOUND")),
            Map.entry(HeroNameTakenException.class, new ApiError(Status.CONFLICT, "HERO_NAME_TAKEN")),
            Map.entry(InvalidHeroNameException.class,
                    new ApiError(UnprocessableStatus.UNPROCESSABLE_CONTENT, "INVALID_HERO_NAME")),
            Map.entry(InvalidAbilityScoreException.class,
                    new ApiError(UnprocessableStatus.UNPROCESSABLE_CONTENT, "INVALID_ABILITY_SCORE")));

    @Override
    public Response toResponse(DomainException exception) {
        return ERRORS.getOrDefault(exception.getClass(), RULE_VIOLATED).toResponse(exception.getMessage());
    }
}
