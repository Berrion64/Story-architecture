package epic.installer;

import epic.api.hero.error.InventoryErrorMappers;
import epic.api.hero.resource.HeroInventoryResource;
import epic.application.hero.inventory.AddItemToInventory;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.CatalogueObjets;
import epic.equipment.api.EquipmentNotFoundExceptionMapper;
import epic.equipment.domain.EquipmentRepository;
import org.glassfish.jersey.server.ResourceConfig;

public final class HeroInventoryInstaller {

    public void register(
            ResourceConfig config,
            HeroRepository heroes,
            EquipmentRepository catalog,
            CatalogueObjets items
    ) {
        config.register(new HeroInventoryResource(
                new AddItemToInventory(heroes, catalog, items)
        ));

        config.register(InventoryErrorMappers.InventoryFull.class);
        config.register(EquipmentNotFoundExceptionMapper.class);
    }
}
