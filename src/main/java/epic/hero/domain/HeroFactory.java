package epic.hero.domain;

public class HeroFactory {

    public Hero create(HeroId id, PlayerId owner, String name, String species, String heroClass,
                       ChosenAbilities chosenAbilities) {
        Species heroSpecies = Species.fromName(species);
        HeroClass chosenClass = HeroClass.fromName(heroClass);
        HeroName heroName = new HeroName(name);
        AbilityScores abilityScores = heroSpecies.applyBonusesTo(AbilityScores.chosen(chosenAbilities));
        EquipmentItem weapon = chosenClass.starterWeapon();
        EquipmentItem armor = chosenClass.starterArmor();
        return new Hero(
                id,
                owner,
                heroName,
                heroSpecies,
                chosenClass,
                abilityScores,
                Level.first(),
                Experience.none(),
                HitPoints.atFirstLevel(chosenClass.baseHitPoints(), abilityScores.modifierOf(Ability.CONSTITUTION)),
                EquippedItems.wearing(weapon, armor),
                Inventory.containing(weapon, armor));
    }
}
