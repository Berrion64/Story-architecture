package epic.domain.hero.entity;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.des.Des;
import epic.domain.hero.inventory.ItemNotInInventoryException;
import epic.domain.hero.inventory.ItemNotUsableException;
import epic.domain.heros.IdentifiantsCatalogue;
import epic.domain.heros.PotionSoin;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.progression.ExperienceProgression;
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
import epic.domain.hero.inventory.InventoryFullException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import epic.domain.heros.EffetTemporaire;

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
    private ExperienceProgression progression;
    private final Inventaire inventaire = new Inventaire();
    private final List<EffetTemporaire> effetsActifs = new ArrayList<>();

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
        effetsActifs.clear();
    }

    public boolean isIncapacitated() {
        return hitPoints.isDepleted();
    }

    public int getLevel() {
        return progression.level();
    }

    public int getExperience() {
        return progression.experience();
    }

    public int awardEliminationExperience() {
        gainLevels(ExperienceProgression.ELIMINATION_EXPERIENCE);
        return ExperienceProgression.ELIMINATION_EXPERIENCE;
    }

    public int hitPointsGainPerLevel() {
        return Math.max(
                1,
                heroClass.baseHitPoints() / 2
                        + getModifier(Ability.CONSTITUTION)
        );
    }

    public int gainExperience(int amount) {
        return gainLevels(amount).size();
    }

    public List<LevelGain> gainLevels(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Invalid experience");
        }

        var gain = progression.addExperience(amount);
        int previousLevel = progression.level();
        progression = gain.updated();

        List<LevelGain> gains = new ArrayList<>();
        for (int newLevel = previousLevel + 1; newLevel <= gain.updated().level(); newLevel++) {
            gains.add(levelUpTo(newLevel));
        }

        return List.copyOf(gains);
    }

    public static int experienceThreshold(int targetLevel) {
        return ExperienceProgression.thresholdForLevel(targetLevel);
    }

    private LevelGain levelUpTo(int targetLevel) {
        int hitPointsGain = hitPointsGainPerLevel();

        hitPoints = hitPoints.isDepleted()
                ? new HitPoints(0, hitPoints.max() + hitPointsGain)
                : hitPoints.increaseBy(hitPointsGain);

        return new LevelGain(targetLevel, hitPointsGain);
    }

    public void ajouterObjet(Objet objet) {
        inventaire.ajouter(objet);
    }

    public Objet trouverObjet(String objetId) {
        return inventaire.trouver(objetId);
    }

    public int drinkPotion(String cle, Des dice) {
        Objet item = inventaire.premierDeCle(cle)
                .orElseThrow(() -> new ItemNotInInventoryException(IdentifiantsCatalogue.equipmentIdDe(cle)));

        if (!(item instanceof PotionSoin potion)) {
            throw new ItemNotUsableException(IdentifiantsCatalogue.equipmentIdDe(cle));
        }

        int before = hitPoints.current();
        heal(potion.tirerSoin(dice));
        inventaire.retirer(potion.id());

        return hitPoints.current() - before;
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

    public void addToInventory(Objet item) {
        if (inventaire.estPlein()) {
            throw new InventoryFullException(Inventaire.CAPACITE_MAX);
        }

        inventaire.ajouter(item);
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

    public List<EffetTemporaire> getEffetsActifs() {
        return List.copyOf(effetsActifs);
    }

    public void ajouterEffet(EffetTemporaire effet) {
        effetsActifs.add(Objects.requireNonNull(effet));
    }
}

