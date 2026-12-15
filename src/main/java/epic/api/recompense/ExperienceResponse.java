package epic.api.recompense;

import java.util.List;

public record ExperienceResponse(String herosId, String herosNom, int xpGagne, int ancienNiveau, int nouveauNiveau,
                                 List<NiveauGagneResponse> niveauxGagnes) {}
