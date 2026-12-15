package epic.application.hero.item;

import epic.application.hero.access.OwnedHeroes;
import epic.domain.des.Des;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.inventory.HeroOutOfCombatException;
import epic.domain.hero.inventory.ItemNotUsableException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.IdentifiantsCatalogue;
import epic.equipment.domain.Equipment;
import epic.equipment.domain.EquipmentId;
import epic.equipment.domain.EquipmentNotFoundException;
import epic.equipment.domain.EquipmentRepository;
import epic.equipment.domain.EquipmentType;

import java.util.Objects;

public final class UseItem {

    private final HeroRepository heroes;
    private final OwnedHeroes ownedHeroes;
    private final EquipmentRepository catalog;
    private final GameParticipation games;
    private final Des dice;

    public UseItem(HeroRepository heroes, EquipmentRepository catalog, GameParticipation games, Des dice) {
        this.heroes = Objects.requireNonNull(heroes);
        this.ownedHeroes = new OwnedHeroes(heroes);
        this.catalog = Objects.requireNonNull(catalog);
        this.games = Objects.requireNonNull(games);
        this.dice = Objects.requireNonNull(dice);
    }

    public synchronized ItemUseOutput execute(UseItemCommand command) {
        Hero hero = ownedHeroes.of(command.caller(), command.heroId());
        Equipment item = usableItem(new EquipmentId(command.equipmentId()));

        if (games.isEliminatedFromGameInProgress(hero.getId())) {
            throw new HeroOutOfCombatException();
        }

        int healed = hero.drinkPotion(IdentifiantsCatalogue.cleDe(item.id().value()), dice);
        heroes.save(hero);

        return new ItemUseOutput(
                item.id().value(),
                healed,
                hero.getHitPoints().current(),
                hero.getHitPoints().max()
        );
    }

    private Equipment usableItem(EquipmentId id) {
        Equipment item = catalog.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));

        if (item.type() != EquipmentType.POTION) {
            throw new ItemNotUsableException(id.value());
        }

        return item;
    }
}
