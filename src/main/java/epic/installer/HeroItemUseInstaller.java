package epic.installer;

import epic.api.hero.error.ItemUseErrorMappers;
import epic.api.hero.resource.HeroItemUseResource;
import epic.application.hero.item.GameParticipation;
import epic.application.hero.item.UseItem;
import epic.domain.des.Des;
import epic.domain.hero.repository.HeroRepository;
import epic.equipment.api.EquipmentNotFoundExceptionMapper;
import epic.equipment.domain.EquipmentRepository;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroItemUseInstaller {

    public void register(
            ResourceConfig config,
            HeroRepository heroes,
            EquipmentRepository catalog,
            GameParticipation games,
            Des dice
    ) {
        config.register(new HeroItemUseResource(
                new UseItem(heroes, catalog, games, dice)
        ));

        config.register(ItemUseErrorMappers.OutOfCombat.class);
        config.register(ItemUseErrorMappers.NotInInventory.class);
        config.register(ItemUseErrorMappers.NotUsable.class);
        config.register(EquipmentNotFoundExceptionMapper.class);
    }
}
