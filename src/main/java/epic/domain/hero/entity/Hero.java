package epic.domain.hero.entity;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.progression.ExperienceProgression;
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
    private final MagicPoints magicPoints;
    private final InitialEquipment initialEquipment;

    private HitPoints hitPoints;
    private ExperienceProgression progression;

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
        this(
                id,
                ownerId,
                name,
                species,
                heroClass,
                abilities,
                hitPoints,
                magicPoints,
                equipment,
                ExperienceProgression.initial()
        );
    }

    public Hero(
            HeroId id,
            PlayerId ownerId,
            HeroName name,
            Species species,
            HeroClass heroClass,
            Abilities abilities,
            HitPoints hitPoints,
            MagicPoints magicPoints,
            InitialEquipment equipment,
            ExperienceProgression progression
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
        this.progression = Objects.requireNonNull(progression);
    }

    // TODO(B) : Vérifier le propriétaire du héros lors de sa sélection dans le lobby.
    // TODO(C) : Relier les points de vie à l’état réel du combat et partager getModifier.
    // TODO(D) : Relier les points de magie à l’état réel utilisé par les sorts.
    // TODO(E) : Harmoniser Hero avec Heros pour conserver un seul agrégat et un seul inventaire.
    public int awardEliminationExperience() {
        var gain = progression.addExperience(ExperienceProgression.ELIMINATION_EXPERIENCE);
        if (gain.levelsGained() > 0) {
            this.hitPoints = this.hitPoints.increaseBy(hitPointsGainPerLevel() * gain.levelsGained());
        }
        this.progression = gain.updated();
        return gain.experienceGained();
    }

    public int hitPointsGainPerLevel() {
        int baseHalf = heroClass.baseHitPoints() / 2;
        int constitutionModifier = abilities.getModifier(Ability.CONSTITUTION);
        return Math.max(1, baseHalf + constitutionModifier);
    }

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

    public InitialEquipment getInitialEquipment() {
        return initialEquipment;
    }

    public int getLevel() {
        return progression.level();
    }

    public int getExperience() {
        return progression.experience();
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
