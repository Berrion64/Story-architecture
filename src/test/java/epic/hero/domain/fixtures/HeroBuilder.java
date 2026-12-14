package epic.hero.domain.fixtures;

import static epic.hero.domain.fixtures.AbilityScoresFixture.anAbilityScores;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.aHeroName;
import static epic.hero.domain.fixtures.HitPointsFixture.aHitPoints;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;

import epic.hero.domain.AbilityScores;
import epic.hero.domain.EquippedItems;
import epic.hero.domain.Experience;
import epic.hero.domain.Hero;
import epic.hero.domain.HeroClass;
import epic.hero.domain.HeroId;
import epic.hero.domain.HeroName;
import epic.hero.domain.HitPoints;
import epic.hero.domain.Inventory;
import epic.hero.domain.Level;
import epic.hero.domain.PlayerId;
import epic.hero.domain.Species;
import java.util.List;
import java.util.Optional;

public class HeroBuilder {
    private HeroId id = aHeroId();
    private PlayerId ownerId = aPlayerId();
    private HeroName name = aHeroName();
    private Species species = Species.DWARF;
    private HeroClass heroClass = HeroClass.WARRIOR;
    private AbilityScores abilityScores = anAbilityScores();
    private HitPoints hitPoints = aHitPoints();
    private EquippedItems equippedItems = EquippedItems.wearing(
            HeroClass.WARRIOR.starterWeapon(), HeroClass.WARRIOR.starterArmor());
    private Inventory inventory = Inventory.containing(
            HeroClass.WARRIOR.starterWeapon(), HeroClass.WARRIOR.starterArmor());

    public static HeroBuilder aHero() {
        return new HeroBuilder();
    }

    public HeroBuilder withId(HeroId id) {
        this.id = id;
        return this;
    }

    public HeroBuilder ownedBy(PlayerId ownerId) {
        this.ownerId = ownerId;
        return this;
    }

    public HeroBuilder withName(HeroName name) {
        this.name = name;
        return this;
    }

    public HeroBuilder ofSpecies(Species species) {
        this.species = species;
        return this;
    }

    public HeroBuilder ofClass(HeroClass heroClass) {
        this.heroClass = heroClass;
        this.equippedItems = EquippedItems.wearing(heroClass.starterWeapon(), heroClass.starterArmor());
        this.inventory = Inventory.containing(heroClass.starterWeapon(), heroClass.starterArmor());
        return this;
    }

    public HeroBuilder withHitPoints(HitPoints hitPoints) {
        this.hitPoints = hitPoints;
        return this;
    }

    public HeroBuilder withoutEquipment() {
        this.equippedItems = new EquippedItems(Optional.empty(), Optional.empty());
        this.inventory = new Inventory(List.of());
        return this;
    }

    public Hero build() {
        return new Hero(id, ownerId, name, species, heroClass, abilityScores, Level.first(), Experience.none(),
                hitPoints, equippedItems, inventory);
    }
}
