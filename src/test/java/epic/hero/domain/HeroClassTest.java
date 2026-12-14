package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class HeroClassTest {

    @Test
    void warrior_startsWithTwelveBaseHitPoints() {
        assertThat(HeroClass.WARRIOR.baseHitPoints()).isEqualTo(12);
    }

    @Test
    void warrior_startsWithALongswordAndChainMail() {
        assertThat(HeroClass.WARRIOR.starterWeapon()).isEqualTo(new EquipmentItem("longsword", "Épée longue"));
        assertThat(HeroClass.WARRIOR.starterArmor()).isEqualTo(new EquipmentItem("chain-mail", "Armure de mailles"));
    }

    @Test
    void ranger_startsWithTenBaseHitPoints() {
        assertThat(HeroClass.RANGER.baseHitPoints()).isEqualTo(10);
    }

    @Test
    void ranger_startsWithABowAndLeatherArmor() {
        assertThat(HeroClass.RANGER.starterWeapon()).isEqualTo(new EquipmentItem("bow", "Arc"));
        assertThat(HeroClass.RANGER.starterArmor()).isEqualTo(new EquipmentItem("leather-armor", "Armure de cuir"));
    }

    @ParameterizedTest
    @EnumSource(HeroClass.class)
    void fromName_knownName_returnsTheClass(HeroClass heroClass) {
        HeroClass found = HeroClass.fromName(heroClass.name());

        assertThat(found).isEqualTo(heroClass);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "MAGE", "CLERIC", "warrior", "Ranger"})
    void fromName_unknownName_isRefused(String unknown) {
        assertThrows(UnknownOptionException.class, () -> HeroClass.fromName(unknown));
    }

    @Test
    void fromName_unknownName_listsTheAllowedValues() {
        UnknownOptionException exception =
                assertThrows(UnknownOptionException.class, () -> HeroClass.fromName("MAGE"));

        assertThat(exception).hasMessageThat().contains("MAGE");
        assertThat(exception).hasMessageThat().contains("WARRIOR, RANGER");
    }
}
