package epic.hero.domain;

import java.util.Objects;
import java.util.Optional;

public class Hero {
    private final HeroId id;
    private final PlayerId ownerId;
    private final HeroName name;
    private final Species species;
    private final HeroClass heroClass;
    private final AbilityScores abilityScores;
    private final Level level;
    private final Experience experience;
    private final HitPoints hitPoints;
    private final EquippedItems equippedItems;
    private final Inventory inventory;

    public Hero(HeroId id, PlayerId ownerId, HeroName name, Species species, HeroClass heroClass,
                AbilityScores abilityScores, Level level, Experience experience, HitPoints hitPoints,
                EquippedItems equippedItems, Inventory inventory) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.name = Objects.requireNonNull(name);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.abilityScores = Objects.requireNonNull(abilityScores);
        this.level = Objects.requireNonNull(level);
        this.experience = Objects.requireNonNull(experience);
        this.hitPoints = Objects.requireNonNull(hitPoints);
        this.equippedItems = Objects.requireNonNull(equippedItems);
        this.inventory = Objects.requireNonNull(inventory);
    }

    public HeroId id() {
        return id;
    }

    public PlayerId ownerId() {
        return ownerId;
    }

    public void ensureOwnedBy(PlayerId caller) {
        if (!ownerId.equals(caller)) {
            throw new HeroNotOwnedException();
        }
    }

    public HeroName name() {
        return name;
    }

    public Species species() {
        return species;
    }

    public HeroClass heroClass() {
        return heroClass;
    }

    public AbilityScores abilityScores() {
        return abilityScores;
    }

    public Level level() {
        return level;
    }

    public Experience experience() {
        return experience;
    }

    public HitPoints hitPoints() {
        return hitPoints;
    }

    public Optional<EquipmentItem> weapon() {
        return equippedItems.weapon();
    }

    public Optional<EquipmentItem> armor() {
        return equippedItems.armor();
    }

    public Inventory inventory() {
        return inventory;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Hero hero && id.equals(hero.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
