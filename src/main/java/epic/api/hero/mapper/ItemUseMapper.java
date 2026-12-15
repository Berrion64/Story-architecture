package epic.api.hero.mapper;

import epic.api.hero.response.ItemUseResponse;
import epic.application.hero.item.ItemUseOutput;

public final class ItemUseMapper {

    public ItemUseResponse toResponse(ItemUseOutput output) {
        return new ItemUseResponse(
                output.equipmentId(),
                output.healed(),
                new ItemUseResponse.HitPoints(output.currentHitPoints(), output.maxHitPoints())
        );
    }
}
