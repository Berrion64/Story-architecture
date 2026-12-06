package epic.api.error;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import epic.domain.hero.repository.DuplicateHeroNameException;
import java.util.NoSuchElementException;
// TODO(Équipe) : Réutiliser les exceptions et les mappers communs pour éviter les doublons.
public final class PlayerHeroErrorMappers {
 public record ErrorResponse(String error,String description) {}
 public static final class Invalid implements ExceptionMapper<IllegalArgumentException>{public Response toResponse(IllegalArgumentException e){return Response.status(400).entity(new ErrorResponse("INVALID_REQUEST",e.getMessage())).build();}}
 public static final class Missing implements ExceptionMapper<NoSuchElementException>{public Response toResponse(NoSuchElementException e){return Response.status(404).entity(new ErrorResponse("NOT_FOUND",e.getMessage())).build();}}
 public static final class Duplicate implements ExceptionMapper<DuplicateHeroNameException>{public Response toResponse(DuplicateHeroNameException e){return Response.status(409).entity(new ErrorResponse("HERO_NAME_TAKEN",e.getMessage())).build();}}
}
