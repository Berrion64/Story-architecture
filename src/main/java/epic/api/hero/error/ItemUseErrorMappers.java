package epic.api.hero.error;

import epic.api.error.PlayerHeroErrorMappers.ErrorResponse;
import epic.domain.hero.inventory.HeroOutOfCombatException;
import epic.domain.hero.inventory.ItemNotInInventoryException;
import epic.domain.hero.inventory.ItemNotUsableException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public final class ItemUseErrorMappers {

    private ItemUseErrorMappers() {
    }

    private static Response error(int status, String code, RuntimeException exception) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(code, exception.getMessage()))
                .build();
    }

    public static final class OutOfCombat implements ExceptionMapper<HeroOutOfCombatException> {
        @Override
        public Response toResponse(HeroOutOfCombatException exception) {
            return error(409, "HERO_OUT_OF_COMBAT", exception);
        }
    }

    public static final class NotInInventory implements ExceptionMapper<ItemNotInInventoryException> {
        @Override
        public Response toResponse(ItemNotInInventoryException exception) {
            return error(409, "ITEM_NOT_IN_INVENTORY", exception);
        }
    }

    public static final class NotUsable implements ExceptionMapper<ItemNotUsableException> {
        @Override
        public Response toResponse(ItemNotUsableException exception) {
            return error(422, "ITEM_NOT_USABLE", exception);
        }
    }
}
