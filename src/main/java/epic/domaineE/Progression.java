package epic.domaineE;

import epic.modele.Caracteristique;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.shared.Contrats;

import java.util.ArrayList;
import java.util.List;

/** ⚠ HYPOTHÈSES : adapter aux valeurs du PDF (seuils XP, PV gagnés par niveau). */
public final class Progression {
    public static final int NIVEAU_MAX = 5;
    /** XP total requis pour atteindre le niveau (index = niveau). */
    private static final int[] SEUILS_XP = {0, 0, 100, 300, 600, 1000};

    public record NiveauGagne(int niveau, int pvGagnes) {}
    public record ResultatXP(String herosId, int xpGagne, int ancienNiveau, int nouveauNiveau,
                             List<NiveauGagne> niveauxGagnes) {}

    private Progression() {}

    static int pvParNiveau(ClasseHeros c) {
        return switch (c) { case GUERRIER -> 6; case CLERC, VOLEUR -> 5; case MAGICIEN -> 4; };
    }

    public static int niveauPourXP(int xp) {
        int n = 1;
        for (int lvl = 2; lvl <= NIVEAU_MAX; lvl++) if (xp >= SEUILS_XP[lvl]) n = lvl;
        return n;
    }

    /** Division entière égale entre les héros du groupe. */
    public static List<ResultatXP> distribuerXP(List<Heros> groupe, int xpTotal, String partieId) {
        List<ResultatXP> resultats = new ArrayList<>();
        if (groupe.isEmpty()) return resultats;
        int part = xpTotal / groupe.size();
        for (Heros h : groupe) {
            int ancien = h.getNiveau();
            h.setXp(h.getXp() + part);
            List<NiveauGagne> gagnes = new ArrayList<>();
            int cible = niveauPourXP(h.getXp());
            while (h.getNiveau() < cible) {
                h.setNiveau(h.getNiveau() + 1);
                int mod = Contrats.getModificateur(h.getCaracteristiques().getOrDefault(Caracteristique.CONSTITUTION, 10));
                int gain = Math.max(1, pvParNiveau(h.getClasse()) + mod);
                h.setPvMax(h.getPvMax() + gain);
                h.setPvActuels(h.getPvActuels() + gain);
                gagnes.add(new NiveauGagne(h.getNiveau(), gain));
            }
            if (partieId != null) {
                Journal.logEvenement(partieId, h.getNom() + " gagne " + part + " XP");
                for (NiveauGagne n : gagnes)
                    Journal.logEvenement(partieId, h.getNom() + " passe niveau " + n.niveau() + " (+" + n.pvGagnes() + " PV max)");
            }
            resultats.add(new ResultatXP(h.getId(), part, ancien, h.getNiveau(), gagnes));
        }
        return resultats;
    }
}
