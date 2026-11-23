package epic.progression;

import epic.modele.ExperienceNegativeException;
import epic.modele.Heros;

import java.util.ArrayList;
import java.util.List;

public class ServiceProgression {
    public record NiveauGagne(int niveau, int pvMaxGagnes) {}

    public record ResultatXp(String herosId, String herosNom, int xpGagne, int ancienNiveau, int nouveauNiveau,
                             List<NiveauGagne> niveauxGagnes) {}

    private final TableNiveaux table;

    public ServiceProgression(TableNiveaux table) {
        this.table = table;
    }

    public List<ResultatXp> distribuerXp(List<Heros> participants, int xpTotal) {
        if (xpTotal < 0) {
            throw new ExperienceNegativeException(xpTotal);
        }
        if (participants.isEmpty()) {
            return List.of();
        }
        int partEgale = xpTotal / participants.size();
        return participants.stream().map(heros -> accorder(heros, partEgale)).toList();
    }

    private ResultatXp accorder(Heros heros, int xp) {
        int ancienNiveau = heros.getNiveau();
        heros.gagnerXp(xp);
        List<NiveauGagne> gains = monterJusquAuNiveauMerite(heros);
        return new ResultatXp(heros.getId(), heros.getNom(), xp, ancienNiveau, heros.getNiveau(), gains);
    }

    private List<NiveauGagne> monterJusquAuNiveauMerite(Heros heros) {
        List<NiveauGagne> gains = new ArrayList<>();
        int niveauMerite = table.niveauPour(heros.getXp());
        while (heros.getNiveau() < niveauMerite) {
            int pvMaxGagnes = heros.monterDeNiveau();
            gains.add(new NiveauGagne(heros.getNiveau(), pvMaxGagnes));
        }
        return gains;
    }
}
