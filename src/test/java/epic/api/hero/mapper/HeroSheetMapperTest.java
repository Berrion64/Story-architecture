package epic.api.hero.mapper;

import epic.api.hero.request.HeroCreationRequest;
import epic.api.hero.response.HeroSheetResponse;
import epic.api.hero.response.HeroSummaryResponse;
import epic.application.hero.creation.CreateHeroCommand;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class HeroSheetMapperTest {

    private final HeroSheetMapper mapper = new HeroSheetMapper();
    private PlayerId owner;
    private Hero thorin;

    @BeforeEach
    void setUp() {
        owner = PlayerId.generate();
        HeroFactory factory = new HeroFactory(new EquipementInitial(
                CatalogueMemoire.parDefaut(),
                new Equipement(RestrictionsClasse.parDefaut())
        ));
        thorin = factory.create(
                owner,
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new epic.domain.hero.ability.BaseAbilities(15, 12, 14, 8, 10, 10)
        );
    }

    private HeroCreationRequest request(String species, String heroClass, Integer strength) {
        return new HeroCreationRequest(
                "Thorin",
                species,
                heroClass,
                new HeroCreationRequest.Abilities(strength, 12, 14, 8, 10, 10)
        );
    }

    @Test
    void givenCompleteRequest_whenMappingToCommand_thenCarriesTheChosenValues() {
        CreateHeroCommand command = mapper.toCommand(owner, request("DWARF", "WARRIOR", 15));

        assertThat(command.ownerId()).isEqualTo(owner);
        assertThat(command.name()).isEqualTo("Thorin");
        assertThat(command.species()).isEqualTo(Species.DWARF);
        assertThat(command.heroClass()).isEqualTo(HeroClass.WARRIOR);
        assertThat(command.abilities().score(Ability.STRENGTH)).isEqualTo(15);
    }

    @Test
    void givenUnknownSpecies_whenMappingToCommand_thenIllegalArgument() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> mapper.toCommand(owner, request("GNOME", "WARRIOR", 15)));
    }

    @Test
    void givenUnknownClass_whenMappingToCommand_thenIllegalArgument() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> mapper.toCommand(owner, request("DWARF", "PALADIN", 15)));
    }

    @Test
    void givenRequestWithoutAbility_whenCheckingFields_thenIncomplete() {
        assertThat(request("DWARF", "WARRIOR", null).hasAllFields()).isFalse();
        assertThat(request("DWARF", "WARRIOR", 15).hasAllFields()).isTrue();
    }

    @Test
    void givenDwarfWarrior_whenMappingToSheet_thenAbilitiesIncludeSpeciesBonusAndModifier() {
        HeroSheetResponse sheet = mapper.toSheet(thorin);

        assertThat(sheet.abilities().get("strength")).isEqualTo(new HeroSheetResponse.Ability(16, 3));
        assertThat(sheet.abilities().get("constitution")).isEqualTo(new HeroSheetResponse.Ability(16, 3));
        assertThat(sheet.abilities().get("intelligence")).isEqualTo(new HeroSheetResponse.Ability(8, -1));
        assertThat(sheet.abilities().keySet()).containsExactly(
                "strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma").inOrder();
    }

    @Test
    void givenNewHero_whenMappingToSheet_thenLevelOneWithFullHitPointsAndStartingEquipment() {
        HeroSheetResponse sheet = mapper.toSheet(thorin);

        assertThat(sheet.id()).isEqualTo(thorin.getId().toString());
        assertThat(sheet.playerId()).isEqualTo(owner.toString());
        assertThat(sheet.species()).isEqualTo("DWARF");
        assertThat(sheet.heroClass()).isEqualTo("WARRIOR");
        assertThat(sheet.level()).isEqualTo(1);
        assertThat(sheet.experience()).isEqualTo(0);
        assertThat(sheet.hitPoints()).isEqualTo(new HeroSheetResponse.Points(15, 15));
        assertThat(sheet.weapon().name()).isEqualTo("Épée longue");
        assertThat(sheet.armor().name()).isEqualTo("Armure de mailles");
        assertThat(sheet.inventory()).hasSize(2);
    }

    @Test
    void givenWoundedHero_whenMappingToSheet_thenCurrentHitPointsAreReal() {
        thorin.takeDamage(4);

        assertThat(mapper.toSheet(thorin).hitPoints()).isEqualTo(new HeroSheetResponse.Points(11, 15));
    }

    @Test
    void givenHeroWithoutEquipment_whenMappingToSheet_thenWeaponAndArmorAreNull() {
        Hero bare = new HeroFactory().create(
                owner,
                new HeroName("Nue"),
                Species.HUMAN,
                HeroClass.RANGER,
                new epic.domain.hero.ability.BaseAbilities(10, 10, 10, 10, 10, 10)
        );

        HeroSheetResponse sheet = mapper.toSheet(bare);

        assertThat(sheet.weapon()).isNull();
        assertThat(sheet.armor()).isNull();
        assertThat(sheet.inventory()).isEmpty();
    }

    @Test
    void givenHero_whenMappingToSummary_thenKeepsNameSpeciesClassAndLevel() {
        HeroSummaryResponse summary = mapper.toSummary(thorin);

        assertThat(summary).isEqualTo(new HeroSummaryResponse(
                thorin.getId().toString(), "Thorin", "DWARF", "WARRIOR", 1));
    }
}
