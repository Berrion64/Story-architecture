package epic.hero.application;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.AbilityScoresFixture.CHARISMA;
import static epic.hero.domain.fixtures.AbilityScoresFixture.CONSTITUTION;
import static epic.hero.domain.fixtures.AbilityScoresFixture.DEXTERITY;
import static epic.hero.domain.fixtures.AbilityScoresFixture.INTELLIGENCE;
import static epic.hero.domain.fixtures.AbilityScoresFixture.STRENGTH;
import static epic.hero.domain.fixtures.AbilityScoresFixture.WISDOM;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.HERO_ID;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.HitPointsFixture.MAX;
import static epic.hero.domain.fixtures.HitPointsFixture.WOUNDED_CURRENT;
import static epic.hero.domain.fixtures.HitPointsFixture.woundedHitPoints;
import static epic.hero.domain.fixtures.PlayerIdFixture.PLAYER_ID;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroClass;
import epic.hero.domain.Species;
import org.junit.jupiter.api.Test;

class HeroOutputAssemblerTest {

    private final HeroOutputAssembler assembler = new HeroOutputAssembler();

    @Test
    void from_exposesTheIdentityOfTheHero() {
        Hero hero = aHero().build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.id()).isEqualTo(HERO_ID);
        assertThat(output.playerId()).isEqualTo(PLAYER_ID);
        assertThat(output.name()).isEqualTo(HERO_NAME);
    }

    @Test
    void from_exposesTheSpeciesAndTheClassByName() {
        Hero hero = aHero().ofSpecies(Species.ELF).ofClass(HeroClass.RANGER).build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.species()).isEqualTo("ELF");
        assertThat(output.heroClass()).isEqualTo("RANGER");
    }

    @Test
    void from_exposesTheLevelAndTheExperience() {
        Hero hero = aHero().build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.level()).isEqualTo(1);
        assertThat(output.experience()).isEqualTo(0);
    }

    @Test
    void from_exposesEachAbilityScore() {
        Hero hero = aHero().build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.abilities().strength().score()).isEqualTo(STRENGTH);
        assertThat(output.abilities().dexterity().score()).isEqualTo(DEXTERITY);
        assertThat(output.abilities().constitution().score()).isEqualTo(CONSTITUTION);
        assertThat(output.abilities().intelligence().score()).isEqualTo(INTELLIGENCE);
        assertThat(output.abilities().wisdom().score()).isEqualTo(WISDOM);
        assertThat(output.abilities().charisma().score()).isEqualTo(CHARISMA);
    }

    @Test
    void from_exposesTheModifierOfEachAbility() {
        Hero hero = aHero().build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.abilities().strength().modifier()).isEqualTo(3);
        assertThat(output.abilities().dexterity().modifier()).isEqualTo(1);
        assertThat(output.abilities().intelligence().modifier()).isEqualTo(-1);
        assertThat(output.abilities().wisdom().modifier()).isEqualTo(0);
    }

    @Test
    void from_exposesCurrentAndMaximumHitPoints() {
        Hero hero = aHero().withHitPoints(woundedHitPoints()).build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.hitPoints().current()).isEqualTo(WOUNDED_CURRENT);
        assertThat(output.hitPoints().max()).isEqualTo(MAX);
    }

    @Test
    void from_exposesTheEquippedWeaponAndArmor() {
        Hero hero = aHero().ofClass(HeroClass.RANGER).build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.weapon()).isEqualTo(new HeroOutput.Equipment("bow", "Arc"));
        assertThat(output.armor()).isEqualTo(new HeroOutput.Equipment("leather-armor", "Armure de cuir"));
    }

    @Test
    void from_exposesTheInventoryInOrder() {
        Hero hero = aHero().ofClass(HeroClass.WARRIOR).build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.inventory()).containsExactly(
                new HeroOutput.Equipment("longsword", "Épée longue"),
                new HeroOutput.Equipment("chain-mail", "Armure de mailles")).inOrder();
    }

    @Test
    void from_heroWithoutEquipment_hasNoWeaponNoArmorAndAnEmptyInventory() {
        Hero hero = aHero().withoutEquipment().build();

        HeroOutput output = assembler.from(hero);

        assertThat(output.weapon()).isNull();
        assertThat(output.armor()).isNull();
        assertThat(output.inventory()).isEmpty();
    }

    @Test
    void summaryFrom_exposesTheFieldsOfTheHeroList() {
        Hero hero = aHero().ofSpecies(Species.ELF).ofClass(HeroClass.RANGER).build();

        HeroSummaryOutput summary = assembler.summaryFrom(hero);

        assertThat(summary).isEqualTo(new HeroSummaryOutput(HERO_ID, HERO_NAME, "ELF", "RANGER", 1));
    }
}
