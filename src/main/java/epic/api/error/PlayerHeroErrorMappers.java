package epic.api.error;

import epic.domain.hero.repository.DuplicateHeroNameException;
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

    public static final class Missing implements ExceptionMapper<NoSuchElementException> {
        @Override
        public Response toResponse(NoSuchElementException exception) {
            return Response.status(404)
                    .entity(new ErrorResponse("NOT_FOUND", exception.getMessage()))
                    .build();
        }
    }

    public static final class Duplicate implements ExceptionMapper<DuplicateHeroNameException> {
        @Override
        public Response toResponse(DuplicateHeroNameException exception) {
            return Response.status(409)
                    .entity(new ErrorResponse("HERO_NAME_TAKEN", exception.getMessage()))
                    .build();
        }
    }
}
