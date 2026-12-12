package epic.equipment.application;

import epic.equipment.domain.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class EquipmentOutputMapperTest {

    private EquipmentOutputMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new EquipmentOutputMapper();
    }

    @Test
    void givenWeapon_whenMapping_thenReturnsWeaponOutput() {
        Weapon weapon = new Weapon(
                new EquipmentId("longsword"),
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        EquipmentOutput output = mapper.toOutput(weapon);

        assertThat(output.id()).isEqualTo("longsword");
        assertThat(output.name()).isEqualTo("Épée longue");
        assertThat(output.type()).isEqualTo("WEAPON");
        assertThat(output.damageDie()).isEqualTo("1d8");
        assertThat(output.ability()).isEqualTo("STRENGTH");
        assertThat(output.category()).isNull();
        assertThat(output.baseArmorClass()).isNull();
        assertThat(output.healing()).isNull();
    }

    @Test
    void givenLightArmor_whenMapping_thenReturnsArmorOutput() {
        Armor armor = new Armor(
                new EquipmentId("leather-armor"),
                "Armure de cuir",
                ArmorCategory.LIGHT,
                11,
                Ability.DEXTERITY
        );

        EquipmentOutput output = mapper.toOutput(armor);

        assertThat(output.id()).isEqualTo("leather-armor");
        assertThat(output.name()).isEqualTo("Armure de cuir");
        assertThat(output.type()).isEqualTo("ARMOR");
        assertThat(output.category()).isEqualTo("LIGHT");
        assertThat(output.baseArmorClass()).isEqualTo(11);
        assertThat(output.ability()).isEqualTo("DEXTERITY");
        assertThat(output.damageDie()).isNull();
        assertThat(output.healing()).isNull();
    }

    @Test
    void givenHeavyArmor_whenMapping_thenReturnsArmorWithoutAbility() {
        Armor armor = new Armor(
                new EquipmentId("chain-mail"),
                "Armure de mailles",
                ArmorCategory.HEAVY,
                16,
                null
        );

        EquipmentOutput output = mapper.toOutput(armor);

        assertThat(output.id()).isEqualTo("chain-mail");
        assertThat(output.name()).isEqualTo("Armure de mailles");
        assertThat(output.type()).isEqualTo("ARMOR");
        assertThat(output.category()).isEqualTo("HEAVY");
        assertThat(output.baseArmorClass()).isEqualTo(16);
        assertThat(output.ability()).isNull();
        assertThat(output.damageDie()).isNull();
        assertThat(output.healing()).isNull();
    }

    @Test
    void givenPotion_whenMapping_thenReturnsPotionOutput() {
        Potion potion = new Potion(
                new EquipmentId("healing-potion"),
                "Potion de soin",
                "2d4 + 2"
        );

        EquipmentOutput output = mapper.toOutput(potion);

        assertThat(output.id()).isEqualTo("healing-potion");
        assertThat(output.name()).isEqualTo("Potion de soin");
        assertThat(output.type()).isEqualTo("POTION");
        assertThat(output.healing()).isEqualTo("2d4 + 2");
        assertThat(output.damageDie()).isNull();
        assertThat(output.ability()).isNull();
        assertThat(output.category()).isNull();
        assertThat(output.baseArmorClass()).isNull();
    }
}
