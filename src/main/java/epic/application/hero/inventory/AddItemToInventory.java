package epic.application.hero.inventory;

import epic.application.hero.access.OwnedHeroes;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.IdentifiantsCatalogue;
import epic.equipment.domain.Equipment;
import epic.equipment.domain.EquipmentId;
import epic.equipment.domain.EquipmentNotFoundException;
import epic.equipment.domain.EquipmentRepository;

import java.util.Objects;

public final class AddItemToInventory {

    private final HeroRepository heroes;
    private final OwnedHeroes ownedHeroes;
    private final EquipmentRepository catalog;
    private final CatalogueObjets items;

    public AddItemToInventory(HeroRepository heroes, EquipmentRepository catalog, CatalogueObjets items) {
        this.heroes = Objects.requireNonNull(heroes);
        this.ownedHeroes = new OwnedHeroes(heroes);
        this.catalog = Objects.requireNonNull(catalog);
        this.items = Objects.requireNonNull(items);
    }

    public synchronized Hero execute(AddItemCommand command) {
        Hero hero = ownedHeroes.of(command.caller(), command.heroId());
        EquipmentId id = new EquipmentId(command.equipmentId());
        Equipment equipment = catalog.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));

        hero.addToInventory(items.creer(IdentifiantsCatalogue.cleDe(equipment.id().value())));
        heroes.save(hero);

        return hero;
    }
}
