package epic.lobby.api;

import jakarta.validation.constraints.NotBlank;

public record SelectHeroRequest(@NotBlank String heroId) {}
