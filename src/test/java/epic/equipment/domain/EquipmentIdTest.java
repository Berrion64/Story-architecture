package epic.equipment.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EquipmentIdTest {

    @Test
    void givenValidValue_whenCreatingEquipmentId_thenKeepsValue() {
        EquipmentId equipmentId = new EquipmentId("longsword");

        assertThat(equipmentId.value()).isEqualTo("longsword");
    }

    @Test
    void givenNullValue_whenCreatingEquipmentId_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new EquipmentId(null));
    }

    @Test
    void givenEmptyValue_whenCreatingEquipmentId_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new EquipmentId(""));
    }

    @Test
    void givenBlankValue_whenCreatingEquipmentId_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new EquipmentId("   "));
    }

    @Test
    void givenSameValues_whenComparingEquipmentIds_thenAreEqual() {
        EquipmentId first = new EquipmentId("longsword");
        EquipmentId second = new EquipmentId("longsword");

        assertThat(first).isEqualTo(second);
    }
}
