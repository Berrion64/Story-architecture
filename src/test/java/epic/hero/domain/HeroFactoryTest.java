package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.ChosenAbilitiesBuilder.aChosenAbilities;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MAXIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MINIMUM;
import static epic.hero.domain.fixtures.HeroClassFixture.HERO_CLASS;
import static epic.hero.domain.fixtures.HeroClassFixture.OTHER_HERO_CLASS;
import static epic.hero.domain.fixtures.HeroClassFixture.UNKNOWN_HERO_CLASS;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.BLANK_NAME;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.SpeciesFixture.OTHER_SPECIES;
import static epic.hero.domain.fixtures.SpeciesFixture.SPECIES;
import static epic.hero.domain.fixtures.SpeciesFixture.UNKNOWN_SPECIES;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HeroFactoryTest {
    private final HeroFactory factory = new HeroFactory();

    @Test
    void create_dwarfWarrior_addsTheSpeciesBonusesToTheChosenAbilities() {
        ChosenAbilities chosen = aChosenAbilities().build();

        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, chosen);

        assertThat(hero.abilityScores().scoreOf(Ability.STRENGTH).value()).isEqualTo(chosen.strength() + 1);
        assertThat(hero.abilityScores().scoreOf(Ability.CONSTITUTION).value()).isEqualTo(chosen.constitution() + 2);
        assertThat(hero.abilityScores().scoreOf(Ability.DEXTERITY).value()).isEqualTo(chosen.dexterity());
    }

    @Test
    void create_warrior_hasTwelveBaseHitPointsPlusTheFinalConstitutionModifier() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.CONSTITUTION, 14).build();

        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, chosen);

        assertThat(hero.hitPoints()).isEqualTo(new HitPoints(15, 15));
    }

    @Test
    void create_ranger_hasTenBaseHitPointsPlusTheFinalConstitutionModifier() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.CONSTITUTION, 12).build();

        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, OTHER_SPECIES, OTHER_HERO_CLASS, chosen);

        assertThat(hero.hitPoints()).isEqualTo(new HitPoints(11, 11));
    }

    @Test
    void create_startsAtLevelOneWithoutExperience() {
        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.level()).isEqualTo(Level.first());
        assertThat(hero.experience()).isEqualTo(Experience.none());
    }

    @Test
    void create_warrior_equipsALongswordAndChainMail() {
        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.weapon().orElseThrow()).isEqualTo(HeroClass.WARRIOR.starterWeapon());
        assertThat(hero.armor().orElseThrow()).isEqualTo(HeroClass.WARRIOR.starterArmor());
    }

    @Test
    void create_ranger_equipsABowAndLeatherArmor() {
        Hero hero = factory.create(
                aHeroId(), aPlayerId(), HERO_NAME, OTHER_SPECIES, OTHER_HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.weapon().orElseThrow()).isEqualTo(HeroClass.RANGER.starterWeapon());
        assertThat(hero.armor().orElseThrow()).isEqualTo(HeroClass.RANGER.starterArmor());
    }

    @Test
    void create_putsTheStarterEquipmentInTheInventory() {
        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.inventory().items())
                .containsExactly(HeroClass.WARRIOR.starterWeapon(), HeroClass.WARRIOR.starterArmor());
    }

    @Test
    void create_keepsTheNameTheSpeciesTheClassAndTheOwner() {
        Hero hero = factory.create(
                aHeroId(), aPlayerId(), HERO_NAME, OTHER_SPECIES, OTHER_HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.name().value()).isEqualTo(HERO_NAME);
        assertThat(hero.species()).isEqualTo(Species.ELF);
        assertThat(hero.heroClass()).isEqualTo(HeroClass.RANGER);
        assertThat(hero.ownerId()).isEqualTo(aPlayerId());
    }

    @Test
    void create_keepsTheGivenId() {
        Hero hero = factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, aChosenAbilities().build());

        assertThat(hero.id()).isEqualTo(aHeroId());
    }

    @Test
    void create_unknownSpecies_isRefused() {
        ChosenAbilities chosen = aChosenAbilities().build();

        assertThrows(UnknownOptionException.class,
                () -> factory.create(aHeroId(), aPlayerId(), HERO_NAME, UNKNOWN_SPECIES, HERO_CLASS, chosen));
    }

    @Test
    void create_unknownClass_isRefused() {
        ChosenAbilities chosen = aChosenAbilities().build();

        assertThrows(UnknownOptionException.class,
                () -> factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, UNKNOWN_HERO_CLASS, chosen));
    }

    @Test
    void create_blankName_isRefused() {
        ChosenAbilities chosen = aChosenAbilities().build();

        assertThrows(InvalidHeroNameException.class,
                () -> factory.create(aHeroId(), aPlayerId(), BLANK_NAME, SPECIES, HERO_CLASS, chosen));
    }

    @Test
    void create_chosenScoreAboveMaximum_isRefused() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.STRENGTH, CHOSEN_MAXIMUM + 1).build();

        assertThrows(InvalidAbilityScoreException.class,
                () -> factory.create(aHeroId(), aPlayerId(), HERO_NAME, SPECIES, HERO_CLASS, chosen));
    }

    @Test
    void create_unknownSpeciesAndInvalidName_reportsTheSpeciesFirst() {
        ChosenAbilities chosen = aChosenAbilities().build();

        assertThrows(UnknownOptionException.class,
                () -> factory.create(aHeroId(), aPlayerId(), BLANK_NAME, UNKNOWN_SPECIES, HERO_CLASS, chosen));
    }

    @Test
    void create_invalidNameAndInvalidScore_reportsTheNameFirst() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.STRENGTH, CHOSEN_MAXIMUM + 1).build();

        assertThrows(InvalidHeroNameException.class,
                () -> factory.create(aHeroId(), aPlayerId(), BLANK_NAME, SPECIES, HERO_CLASS, chosen));
    }
}
