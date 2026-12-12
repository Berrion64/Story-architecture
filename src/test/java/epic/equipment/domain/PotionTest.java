package epic.equipment.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PotionTest {

    private static final EquipmentId POTION_ID =
            new EquipmentId("healing-potion");

    @Test
    void givenValidPotion_whenCreatingPotion_thenKeepsProperties() {
        Potion potion = new Potion(
                POTION_ID,
                "Potion de soin",
                "2d4 + 2"
        );

        assertThat(potion.id()).isEqualTo(POTION_ID);
        assertThat(potion.name()).isEqualTo("Potion de soin");
        assertThat(potion.healing()).isEqualTo("2d4 + 2");
    }

    @Test
    void givenPotion_whenGettingType_thenReturnsPotionType() {
        Potion potion = new Potion(
                POTION_ID,
                "Potion de soin",
                "2d4 + 2"
        );

        assertThat(potion.type()).isEqualTo(EquipmentType.POTION);
    }

    @Test
    void givenBlankName_whenCreatingPotion_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Potion(
                        POTION_ID,
                        "",
                        "2d4 + 2"
                ));
    }

    @Test
    void givenBlankHealing_whenCreatingPotion_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Potion(
                        POTION_ID,
                        "Potion de soin",
                        ""
                ));
    }
}