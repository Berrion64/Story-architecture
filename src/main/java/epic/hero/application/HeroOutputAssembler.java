package epic.hero.application;

import epic.hero.domain.Ability;
import epic.hero.domain.EquipmentItem;
import epic.hero.domain.Hero;
import java.util.Optional;

public class HeroOutputAssembler {

    public HeroOutput from(Hero hero) {
        return new HeroOutput(
                hero.id().value(),
                hero.ownerId().value(),
                hero.name().value(),
                hero.species().name(),
                hero.heroClass().name(),
                hero.level().value(),
                hero.experience().value(),
                abilitiesOf(hero),
                new HeroOutput.HitPoints(hero.hitPoints().current(), hero.hitPoints().max()),
                optionalEquipmentOf(hero.weapon()),
                optionalEquipmentOf(hero.armor()),
                hero.inventory().items().stream().map(this::equipmentOf).toList());
    }

    public HeroSummaryOutput summaryFrom(Hero hero) {
        return new HeroSummaryOutput(
                hero.id().value(),
                hero.name().value(),
                hero.species().name(),
                hero.heroClass().name(),
                hero.level().value());
    }

    private HeroOutput.Abilities abilitiesOf(Hero hero) {
        return new HeroOutput.Abilities(
                abilityOf(hero, Ability.STRENGTH),
                abilityOf(hero, Ability.DEXTERITY),
                abilityOf(hero, Ability.CONSTITUTION),
                abilityOf(hero, Ability.INTELLIGENCE),
                abilityOf(hero, Ability.WISDOM),
                abilityOf(hero, Ability.CHARISMA));
    }

    private HeroOutput.Ability abilityOf(Hero hero, Ability ability) {
        return new HeroOutput.Ability(
                hero.abilityScores().scoreOf(ability).value(), hero.abilityScores().modifierOf(ability));
    }

    private HeroOutput.Equipment optionalEquipmentOf(Optional<EquipmentItem> item) {
        return item.map(this::equipmentOf).orElse(null);
    }

    private HeroOutput.Equipment equipmentOf(EquipmentItem item) {
        return new HeroOutput.Equipment(item.id(), item.name());
    }
}
