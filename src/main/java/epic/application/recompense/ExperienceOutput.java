package epic.application.recompense;

import epic.domain.progression.ServiceProgression.ResultatXp;

import java.util.List;

public record ExperienceOutput(String herosId, String herosNom, int xpGagne, int ancienNiveau, int nouveauNiveau,
                               List<NiveauGagneOutput> niveauxGagnes) {

    public static ExperienceOutput de(ResultatXp resultat) {
        return new ExperienceOutput(resultat.herosId(), resultat.herosNom(), resultat.xpGagne(),
                resultat.ancienNiveau(), resultat.nouveauNiveau(), resultat.niveauxGagnes().stream()
                .map(gain -> new NiveauGagneOutput(gain.niveau(), gain.pvMaxGagnes()))
                .toList());
    }
}
