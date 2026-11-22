package epic.progression;

import epic.modele.Caracteristique;
import epic.modele.Heros;

import java.util.ArrayList;
import java.util.List;

/**
 * Distribution de l'expérience et montée de niveau (§15 du PDF).
 * <ul>
 *   <li>L'XP totale est répartie également : seule la partie entière de la division est conservée.</li>
 *   <li>Niveaux 1 à 5. À chaque niveau gagné, les PV maximum augmentent de
 *       {@code PV de base de la classe / 2 + modificateur de Constitution} (minimum 1).</li>
 * </ul>
 */
public class ServiceProgression {

    public record NiveauGagne(int niveau, int pvMaxGagnes) {}

    public record ResultatXp(String herosId, String herosNom, int xpGagne, int ancienNiveau, int nouveauNiveau,
                             List<NiveauGagne> niveauxGagnes) {}

    private final TableNiveaux table;

    public ServiceProgression(TableNiveaux table) {
        this.table = table;
    }

    /** Répartit {@code xpTotal} également entre les héros ayant participé (division entière). */
    public List<ResultatXp> distribuerXp(List<Heros> participants, int xpTotal) {
        if (xpTotal < 0) {
            throw new IllegalArgumentException("L'expérience à distribuer ne peut pas être négative");
        }
        if (participants.isEmpty()) {
            return List.of();
        }
        int part = xpTotal / participants.size();
        return participants.stream().map(heros -> accorder(heros, part)).toList();
    }

    private ResultatXp accorder(Heros heros, int xp) {
        int ancienNiveau = heros.getNiveau();
        heros.setXp(heros.getXp() + xp);
        List<NiveauGagne> gains = monterJusquAuNiveauMerite(heros);
        return new ResultatXp(heros.getId(), heros.getNom(), xp, ancienNiveau, heros.getNiveau(), gains);
    }

    private List<NiveauGagne> monterJusquAuNiveauMerite(Heros heros) {
        List<NiveauGagne> gains = new ArrayList<>();
        int niveauVise = table.niveauPour(heros.getXp());
        while (heros.getNiveau() < niveauVise) {
            gains.add(monterDUnNiveau(heros));
        }
        return gains;
    }

    /**
     * Seuls les PV MAXIMUM augmentent (le PDF ne dit rien des PV actuels). Ainsi un héros à 0 PV qui monte de niveau
     * reste hors combat : un gain de niveau ne le ressuscite pas.
     */
    private NiveauGagne monterDUnNiveau(Heros heros) {
        int gain = gainPvMax(heros);
        heros.setNiveau(heros.getNiveau() + 1);
        heros.setPvMax(heros.getPvMax() + gain);
        return new NiveauGagne(heros.getNiveau(), gain);
    }

    private int gainPvMax(Heros heros) {
        int gain = heros.getClasse().getPvBase() / 2 + heros.getModificateur(Caracteristique.CONSTITUTION);
        return Math.max(1, gain);
    }
}
