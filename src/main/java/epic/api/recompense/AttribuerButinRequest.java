package epic.api.recompense;

import jakarta.validation.constraints.NotBlank;

public record AttribuerButinRequest(@NotBlank(message = "« herosId » est requis.") String herosId) {}
