package epic.api.error;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.consultation.PlayerNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.InvalidCredentialsException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.hero.ability.InvalidAbilityScoreException;
import epic.domain.hero.identity.InvalidHeroNameException;
import epic.domain.hero.repository.DuplicateHeroNameException;
import epic.domain.player.repository.DuplicateEmailException;
import epic.domain.player.repository.DuplicatePseudonymException;
import epic.domain.player.security.PasswordTooShortException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.NoSuchElementException;

// TODO(Équipe) : Réutiliser les exceptions et les mappers communs pour éviter les doublons.
public final class PlayerHeroErrorMappers {

    public record ErrorResponse(String error, String description) {}

    public static final class Invalid implements ExceptionMapper<IllegalArgumentException> {
        @Override
        public Response toResponse(IllegalArgumentException exception) {
            return Response.status(400)
                    .entity(new ErrorResponse("INVALID_REQUEST", exception.getMessage()))
                    .build();
        }
    }

    public static final class BadRequest implements ExceptionMapper<BadRequestException> {
        @Override
        public Response toResponse(BadRequestException exception) {
            return Response.status(400)
                    .entity(new ErrorResponse("INVALID_REQUEST", exception.getMessage()))
                    .build();
        }
    }

    public static final class NotAuthenticated implements ExceptionMapper<NotAuthenticatedException> {
        @Override
        public Response toResponse(NotAuthenticatedException exception) {
            return Response.status(401)
                    .entity(new ErrorResponse("NOT_AUTHENTICATED", exception.getMessage()))
                    .build();
        }
    }

    public static final class InvalidCredentials implements ExceptionMapper<InvalidCredentialsException> {
        @Override
        public Response toResponse(InvalidCredentialsException exception) {
            return Response.status(401)
                    .entity(new ErrorResponse("INVALID_CREDENTIALS", exception.getMessage()))
                    .build();
        }
    }

    public static final class Forbidden implements ExceptionMapper<ForbiddenActionException> {
        @Override
        public Response toResponse(ForbiddenActionException exception) {
            return Response.status(403)
                    .entity(new ErrorResponse("FORBIDDEN", exception.getMessage()))
                    .build();
        }
    }

    public static final class PlayerNotFound implements ExceptionMapper<PlayerNotFoundException> {
        @Override
        public Response toResponse(PlayerNotFoundException exception) {
            return Response.status(404)
                    .entity(new ErrorResponse("PLAYER_NOT_FOUND", exception.getMessage()))
                    .build();
        }
    }

    public static final class Missing implements ExceptionMapper<NoSuchElementException> {
        @Override
        public Response toResponse(NoSuchElementException exception) {
            return Response.status(404)
                    .entity(new ErrorResponse("NOT_FOUND", exception.getMessage()))
                    .build();
        }
    }

    public static final class DuplicateHero implements ExceptionMapper<DuplicateHeroNameException> {
        @Override
        public Response toResponse(DuplicateHeroNameException exception) {
            return Response.status(409)
                    .entity(new ErrorResponse("HERO_NAME_TAKEN", exception.getMessage()))
                    .build();
        }
    }

    public static final class DuplicatePseudonym implements ExceptionMapper<DuplicatePseudonymException> {
        @Override
        public Response toResponse(DuplicatePseudonymException exception) {
            return Response.status(409)
                    .entity(new ErrorResponse("PSEUDONYM_TAKEN", exception.getMessage()))
                    .build();
        }
    }

    public static final class DuplicateEmail implements ExceptionMapper<DuplicateEmailException> {
        @Override
        public Response toResponse(DuplicateEmailException exception) {
            return Response.status(409)
                    .entity(new ErrorResponse("EMAIL_TAKEN", exception.getMessage()))
                    .build();
        }
    }

    public static final class PasswordTooShort implements ExceptionMapper<PasswordTooShortException> {
        @Override
        public Response toResponse(PasswordTooShortException exception) {
            return Response.status(422)
                    .entity(new ErrorResponse("PASSWORD_TOO_SHORT", exception.getMessage()))
                    .build();
        }
    }

    public static final class InvalidHeroName implements ExceptionMapper<InvalidHeroNameException> {
        @Override
        public Response toResponse(InvalidHeroNameException exception) {
            return Response.status(422)
                    .entity(new ErrorResponse("INVALID_HERO_NAME", exception.getMessage()))
                    .build();
        }
    }

    public static final class InvalidAbilityScore implements ExceptionMapper<InvalidAbilityScoreException> {
        @Override
        public Response toResponse(InvalidAbilityScoreException exception) {
            return Response.status(422)
                    .entity(new ErrorResponse("INVALID_ABILITY_SCORE", exception.getMessage()))
                    .build();
        }
    }

    public static final class HeroNotFound implements ExceptionMapper<HeroNotFoundException> {
        @Override
        public Response toResponse(HeroNotFoundException exception) {
            return Response.status(404)
                    .entity(new ErrorResponse("HERO_NOT_FOUND", exception.getMessage()))
                    .build();
        }
    }
}
