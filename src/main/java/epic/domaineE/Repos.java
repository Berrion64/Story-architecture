package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Partie;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.ArrayList;
import java.util.List;

public final class Repos {
    public record EtatRepos(String herosId, int pvActuels, int magieActuelle) {}

    private Repos() {}

    /** Restaure PV/magie, retire les effets. Interdit en combat (combatActifId fourni par B). */
    public static List<EtatRepos> effectuer(Partie partie, List<Heros> groupe) {
        if (partie.getCombatActifId() != null) {
            throw new ErreurJeu(CodeErreur.REPOS_INTERDIT_EN_COMBAT, "Impossible de se reposer pendant un combat", 409);
        }
        List<EtatRepos> etats = new ArrayList<>();
        for (Heros h : groupe) {
            h.setPvActuels(h.getPvMax());
            h.setMagieActuelle(h.getMagieMax());
            h.getEffetsActifs().clear();
            etats.add(new EtatRepos(h.getId(), h.getPvActuels(), h.getMagieActuelle()));
        }
        Journal.logEvenement(partie.getId(), "Le groupe prend un repos : PV et magie restaurés, effets retirés");
        return etats;
    }
}
