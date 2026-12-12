package epic.equipment.api;

import epic.equipment.application.EquipmentOutput;

import jakarta.json.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class EquipmentResponseMapperTest {

    private EquipmentResponseMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new EquipmentResponseMapper();
    }

    @Test
    void givenWeaponOutput_whenMapping_thenReturnsWeaponResponse() {
        EquipmentOutput output = new EquipmentOutput(
                "longsword",
                "Épée longue",
                "WEAPON",
                "1d8",
                "STRENGTH",
                null,
                null,
                null
        );

        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("id")).isEqualTo("longsword");
        assertThat(response.getString("name")).isEqualTo("Épée longue");
        assertThat(response.getString("type")).isEqualTo("WEAPON");
        assertThat(response.getString("damageDie")).isEqualTo("1d8");
        assertThat(response.getString("ability")).isEqualTo("STRENGTH");

        assertThat(response.keySet()).containsExactly(
                "id",
                "name",
                "type",
                "damageDie",
                "ability"
        );
    }

    @Test
    void givenLightArmorOutput_whenMapping_thenReturnsLightArmorResponse() {
        EquipmentOutput output = new EquipmentOutput(
                "leather-armor",
                "Armure de cuir",
                "ARMOR",
                null,
                "DEXTERITY",
                "LIGHT",
                11,
                null
        );

        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("id")).isEqualTo("leather-armor");
        assertThat(response.getString("name")).isEqualTo("Armure de cuir");
        assertThat(response.getString("type")).isEqualTo("ARMOR");
        assertThat(response.getString("category")).isEqualTo("LIGHT");
        assertThat(response.getInt("baseArmorClass")).isEqualTo(11);
        assertThat(response.getString("ability")).isEqualTo("DEXTERITY");

        assertThat(response.keySet()).containsExactly(
                "id",
                "name",
                "type",
                "category",
                "baseArmorClass",
                "ability"
        );
    }

    @Test
    void givenHeavyArmorOutput_whenMapping_thenReturnsNullAbility() {
        EquipmentOutput output = new EquipmentOutput(
                "chain-mail",
                "Armure de mailles",
                "ARMOR",
                null,
                null,
                "HEAVY",
                16,
                null
        );

        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("id")).isEqualTo("chain-mail");
        assertThat(response.getString("name")).isEqualTo("Armure de mailles");
        assertThat(response.getString("type")).isEqualTo("ARMOR");
        assertThat(response.getString("category")).isEqualTo("HEAVY");
        assertThat(response.getInt("baseArmorClass")).isEqualTo(16);
        assertThat(response.containsKey("ability")).isTrue();
        assertThat(response.isNull("ability")).isTrue();

        assertThat(response.keySet()).containsExactly(
                "id",
                "name",
                "type",
                "category",
                "baseArmorClass",
                "ability"
        );
    }

    @Test
    void givenPotionOutput_whenMapping_thenReturnsPotionResponse() {
        EquipmentOutput output = new EquipmentOutput(
                "healing-potion",
                "Potion de soin",
                "POTION",
                null,
                null,
                null,
                null,
                "2d4 + 2"
        );

        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("id")).isEqualTo("healing-potion");
        assertThat(response.getString("name")).isEqualTo("Potion de soin");
        assertThat(response.getString("type")).isEqualTo("POTION");
        assertThat(response.getString("healing")).isEqualTo("2d4 + 2");

        assertThat(response.keySet()).containsExactly(
                "id",
                "name",
                "type",
                "healing"
        );
    }
}
