package epic.api.combat;

import jakarta.validation.constraints.NotBlank;

public record AttaqueRequest(@NotBlank String targetHeroId) {}
