package epic.equipment.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArmorTest {

    private static final EquipmentId ARMOR_ID =
            new EquipmentId("leather-armor");

    @Test
    void givenLightArmor_whenCreatingArmor_thenKeepsProperties() {
        Armor armor = new Armor(
                ARMOR_ID,
                "Armure de cuir",
                ArmorCategory.LIGHT,
                11,
                Ability.DEXTERITY
        );

        assertThat(armor.id()).isEqualTo(ARMOR_ID);
        assertThat(armor.name()).isEqualTo("Armure de cuir");
        assertThat(armor.category()).isEqualTo(ArmorCategory.LIGHT);
        assertThat(armor.baseArmorClass()).isEqualTo(11);
        assertThat(armor.ability()).isEqualTo(Ability.DEXTERITY);
    }

    @Test
    void givenHeavyArmor_whenCreatingArmor_thenAllowsNullAbility() {
        Armor armor = new Armor(
                new EquipmentId("chain-mail"),
                "Armure de mailles",
                ArmorCategory.HEAVY,
                16,
                null
        );

        assertThat(armor.category()).isEqualTo(ArmorCategory.HEAVY);
        assertThat(armor.baseArmorClass()).isEqualTo(16);
        assertThat(armor.ability()).isNull();
    }

    @Test
    void givenArmor_whenGettingType_thenReturnsArmorType() {
        Armor armor = new Armor(
                ARMOR_ID,
                "Armure de cuir",
                ArmorCategory.LIGHT,
                11,
                Ability.DEXTERITY
        );

        assertThat(armor.type()).isEqualTo(EquipmentType.ARMOR);
    }

    @Test
    void givenInvalidArmorClass_whenCreatingArmor_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Armor(
                        ARMOR_ID,
                        "Armure de cuir",
                        ArmorCategory.LIGHT,
                        0,
                        Ability.DEXTERITY
                ));
    }

    @Test
    void givenBlankName_whenCreatingArmor_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Armor(
                        ARMOR_ID,
                        "",
                        ArmorCategory.LIGHT,
                        11,
                        Ability.DEXTERITY
                ));
    }

    @Test
    void givenNullCategory_whenCreatingArmor_thenThrowsException() {
        assertThrows(NullPointerException.class,
                () -> new Armor(
                        ARMOR_ID,
                        "Armure de cuir",
                        null,
                        11,
                        Ability.DEXTERITY
                ));
    }
}
