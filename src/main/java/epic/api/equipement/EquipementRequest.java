package epic.api.equipement;
import jakarta.validation.constraints.NotBlank;
public record EquipementRequest(@NotBlank String equipmentId) {}
