package epic.api.recompense;

import java.util.List;

public record RecompensesResponse(List<ExperienceResponse> experience, List<ButinResponse> butin) {}
