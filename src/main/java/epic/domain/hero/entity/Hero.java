package epic.domain.hero.entity;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.resource.MagicPoints;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class Hero {

    private final HeroId id;
    private final PlayerId ownerId;
    private final HeroName name;
    private final Species species;
    private final HeroClass heroClass;
    private final Abilities abilities;
    private HitPoints hitPoints;
    private MagicPoints magicPoints;
    private final InitialEquipment initialEquipment;

    public Hero(
            HeroId id,
            PlayerId ownerId,
            HeroName name,
            Species species,
            HeroClass heroClass,
            Abilities abilities,
            HitPoints hitPoints,
            MagicPoints magicPoints,
            InitialEquipment equipment
    ) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.name = Objects.requireNonNull(name);
        this.species = Objects.requireNonNull(species);
        this.heroClass = Objects.requireNonNull(heroClass);
        this.abilities = Objects.requireNonNull(abilities);
        this.hitPoints = Objects.requireNonNull(hitPoints);
        this.magicPoints = Objects.requireNonNull(magicPoints);
        this.initialEquipment = Objects.requireNonNull(equipment);
    }

    // TODO(B) : Vérifier le propriétaire du héros lors de sa sélection dans le lobby.
    // TODO(C) : Relier les points de vie à l’état réel du combat et partager getModifier.
    // TODO(D) : Relier les points de magie à l’état réel utilisé par les sorts.
    // TODO(E) : Remplacer le niveau et l’expérience initiaux constants par l’état de progression partagé.
    // TODO(E) : Harmoniser Hero avec Heros pour conserver un seul agrégat et un seul inventaire.
    public HeroId getId() {
        return id;
    }

    public PlayerId getOwnerId() {
        return ownerId;
    }

    public HeroName getName() {
        return name;
    }

    public Species getSpecies() {
        return species;
    }

    public HeroClass getHeroClass() {
        return heroClass;
    }

    public Abilities getAbilities() {
        return abilities;
    }

    public int getModifier(Ability ability) {
        return abilities.getModifier(ability);
    }

    public HitPoints getHitPoints() {
        return hitPoints;
    }

    public MagicPoints getMagicPoints() {
        return magicPoints;
    }

    private int level = 1;
    private int experience = 0;

    public InitialEquipment getInitialEquipment() {
        return initialEquipment;
    }

    public void takeDamage(int amount) {
        hitPoints = hitPoints.takeDamage(amount);
    }

    public void heal(int amount) {
        hitPoints = hitPoints.heal(amount);
    }

    public boolean spendMagic(int amount) {
        if (!magicPoints.canSpend(amount)) {
            return false;
        }

        magicPoints = magicPoints.spend(amount);
        return true;
    }

    public void rest() {
        hitPoints = hitPoints.restore();
        magicPoints = magicPoints.restore();
    }

    public boolean isIncapacitated() {
        return hitPoints.isDepleted();
    }

    public int getLevel() {
        return level;
    }

    public int getExperience() {
        return experience;
    }

    public int gainExperience(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Invalid experience");
        }

        if (amount == 0 || level >= 5) {
            return 0;
        }

        experience = Math.addExact(experience, amount);
        int levelsGained = 0;

        while (level < 5 && experience >= experienceThreshold(level + 1)) {
            levelUp();
            levelsGained++;
        }

        return levelsGained;
    }

    public static int experienceThreshold(int targetLevel) {
        return switch (targetLevel) {
            case 1 -> 0;
            case 2 -> 300;
            case 3 -> 900;
            case 4 -> 2700;
            case 5 -> 6500;
            default -> throw new IllegalArgumentException("Invalid level");
        };
    }

    private void levelUp() {
        level++;

        int hitPointsGain = Math.max(
                1,
                heroClass.baseHitPoints() / 2
                        + 1
                        + getModifier(Ability.CONSTITUTION)
        );

        hitPoints = new HitPoints(
                hitPoints.current() + hitPointsGain,
                hitPoints.max() + hitPointsGain
        );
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
