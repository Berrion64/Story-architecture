package epic.equipment.api;

import epic.equipment.application.EquipmentOutput;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

public class EquipmentResponseMapper {

    public JsonObject toResponse(EquipmentOutput output) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("id", output.id())
                .add("name", output.name())
                .add("type", output.type());

        switch (output.type()) {
            case "WEAPON" -> addWeaponProperties(builder, output);
            case "ARMOR" -> addArmorProperties(builder, output);
            case "POTION" -> addPotionProperties(builder, output);
            default -> throw new IllegalArgumentException(
                    "Unsupported equipment type"
            );
        }

        return builder.build();
    }

    private void addWeaponProperties(
            JsonObjectBuilder builder,
            EquipmentOutput output
    ) {
        builder.add("damageDie", output.damageDie());
        builder.add("ability", output.ability());
    }

    private void addArmorProperties(
            JsonObjectBuilder builder,
            EquipmentOutput output
    ) {
        builder.add("category", output.category());
        builder.add("baseArmorClass", output.baseArmorClass());

        if (output.ability() == null) {
            builder.addNull("ability");
        } else {
            builder.add("ability", output.ability());
        }
    }

    private void addPotionProperties(
            JsonObjectBuilder builder,
            EquipmentOutput output
    ) {
        builder.add("healing", output.healing());
    }
}
