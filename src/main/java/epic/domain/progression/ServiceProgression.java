package epic.domain.progression;

import epic.domain.hero.entity.Hero;

import java.util.List;

public class ServiceProgression {
    public record NiveauGagne(int niveau, int pvMaxGagnes) {}

    public record ResultatXp(String herosId, String herosNom, int xpGagne, int ancienNiveau, int nouveauNiveau,
                             List<NiveauGagne> niveauxGagnes) {}

    public List<ResultatXp> distribuerXp(List<Hero> participants, int xpTotal) {
        if (xpTotal < 0) {
            throw new ExperienceNegativeException(xpTotal);
        }
        if (participants.isEmpty()) {
            return List.of();
        }
        int partEgale = xpTotal / participants.size();
        return participants.stream().map(hero -> accorder(hero, partEgale)).toList();
    }

    private ResultatXp accorder(Hero hero, int xp) {
        int ancienNiveau = hero.getLevel();
        List<NiveauGagne> gains = hero.gainLevels(xp).stream()
                .map(gain -> new NiveauGagne(gain.level(), gain.maxHitPointsGained()))
                .toList();
        return new ResultatXp(hero.getId().toString(), hero.getName().value(), xp, ancienNiveau,
                hero.getLevel(), gains);
    }
}
