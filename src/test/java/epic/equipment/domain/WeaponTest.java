package epic.equipment.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeaponTest {

    private static final EquipmentId WEAPON_ID =
            new EquipmentId("longsword");

    @Test
    void givenValidWeapon_whenCreatingWeapon_thenKeepsProperties() {
        Weapon weapon = new Weapon(
                WEAPON_ID,
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        assertThat(weapon.id()).isEqualTo(WEAPON_ID);
        assertThat(weapon.name()).isEqualTo("Épée longue");
        assertThat(weapon.damageDie()).isEqualTo("1d8");
        assertThat(weapon.ability()).isEqualTo(Ability.STRENGTH);
    }

    @Test
    void givenWeapon_whenGettingType_thenReturnsWeaponType() {
        Weapon weapon = new Weapon(
                WEAPON_ID,
                "Épée longue",
                "1d8",
                Ability.STRENGTH
        );

        assertThat(weapon.type()).isEqualTo(EquipmentType.WEAPON);
    }

    @Test
    void givenBlankName_whenCreatingWeapon_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Weapon(
                        WEAPON_ID,
                        "",
                        "1d8",
                        Ability.STRENGTH
                ));
    }

    @Test
    void givenBlankDamageDie_whenCreatingWeapon_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Weapon(
                        WEAPON_ID,
                        "Épée longue",
                        "",
                        Ability.STRENGTH
                ));
    }

    @Test
    void givenNullAbility_whenCreatingWeapon_thenThrowsException() {
        assertThrows(NullPointerException.class,
                () -> new Weapon(
                        WEAPON_ID,
                        "Épée longue",
                        "1d8",
                        null
                ));
    }
}
