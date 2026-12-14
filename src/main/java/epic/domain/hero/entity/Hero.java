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
import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Equipable;
import epic.domain.heros.Inventaire;
import epic.domain.heros.Objet;
import epic.domain.heros.EquipementIncompatibleException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class Hero {

    private static final int MAX_LEVEL = 5;

    private final HeroId id;
    private final PlayerId ownerId;
    private final HeroName name;
    private final Species species;
    private final HeroClass heroClass;
    private final Abilities abilities;
    private HitPoints hitPoints;
    private MagicPoints magicPoints;
    private final InitialEquipment initialEquipment;
    private final Inventaire inventaire = new Inventaire();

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
        return gainLevels(amount).size();
    }

    public List<LevelGain> gainLevels(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Invalid experience");
        }

        experience = Math.addExact(experience, amount);

        List<LevelGain> gains = new ArrayList<>();

        while (level < MAX_LEVEL
                && experience >= experienceThreshold(level + 1)) {
            gains.add(levelUp());
        }

        return List.copyOf(gains);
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

    private LevelGain levelUp() {
        level++;

        int hitPointsGain = Math.max(
                1,
                heroClass.baseHitPoints() / 2
                        + getModifier(Ability.CONSTITUTION)
        );

        int currentHitPoints = hitPoints.isDepleted()
                ? 0
                : hitPoints.current() + hitPointsGain;

        hitPoints = new HitPoints(
                currentHitPoints,
                hitPoints.max() + hitPointsGain
        );

        return new LevelGain(level, hitPointsGain);
    }

    public void ajouterObjet(Objet objet) {
        inventaire.ajouter(objet);
    }

    public Objet trouverObjet(String objetId) {
        return inventaire.trouver(objetId);
    }

    public Objet retirerObjet(String objetId) {
        return inventaire.retirer(objetId);
    }

    public void equiper(Equipable equipable) {
        Objet objet = inventaire.trouver(equipable.id());

        if (!(objet instanceof Equipable objetPossede)) {
            throw new IllegalArgumentException(
                    "L'objet ne peut pas être équipé."
            );
        }

        if (!heroClass.allowsEquipment(objetPossede)) {
            throw new EquipementIncompatibleException(
                    heroClass,
                    objetPossede.nom()
            );
        }

        objetPossede.equiperSur(inventaire);
    }

    public void desequiperArme() {
        inventaire.desequiperArme();
    }

    public void desequiperArmure() {
        inventaire.desequiperArmure();
    }

    public Optional<Arme> armeEquipee() {
        return inventaire.armeEquipee();
    }

    public Optional<Armure> armureEquipee() {
        return inventaire.armureEquipee();
    }

    public List<Objet> objets() {
        return inventaire.objets();
    }

    public int nombreObjets() {
        return inventaire.taille();
    }

    public int classeArmureBase() {
        int modificateurDexterite = getModifier(Ability.DEXTERITY);

        return armureEquipee()
                .map(armure -> armure.calculerCA(modificateurDexterite))
                .orElse(Armure.CA_SANS_ARMURE + modificateurDexterite);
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
