package epic.api.hero.error;

import epic.api.error.PlayerHeroErrorMappers.ErrorResponse;
import epic.domain.hero.inventory.InventoryFullException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public final class InventoryErrorMappers {

    private InventoryErrorMappers() {
    }

    public static final class InventoryFull implements ExceptionMapper<InventoryFullException> {
        @Override
        public Response toResponse(InventoryFullException exception) {
            return Response.status(409)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse("INVENTORY_FULL", exception.getMessage()))
                    .build();
        }
    }
}
