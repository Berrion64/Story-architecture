package epic.repos;

import epic.journal.Journal;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;

/**
 * Repos entre les combats (§15 du PDF) : restaure tous les PV et tous les points de magie des héros du groupe
 * et retire leurs effets temporaires. Interdit pendant un combat, et une fois la partie terminée
 * (sinon un repos ressusciterait un groupe entièrement vaincu).
 */
public class ServiceRepos {

    public record EtatRepos(String herosId, String herosNom, int pvActuels, int magieActuelle) {}

    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final Journal journal;

    public ServiceRepos(DepotParties parties, DepotHeros herosDepot, Journal journal) {
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.journal = journal;
    }

    public List<EtatRepos> effectuer(String partieId) {
        Partie partie = parties.obtenirPartie(partieId);
        verifierReposPossible(partie);
        List<EtatRepos> etats = herosDepot.obtenirGroupe(partie.getGroupe()).stream().map(this::restaurer).toList();
        journal.logEvenement(partieId, "Le groupe prend un repos : PV et magie restaurés, effets retirés");
        return etats;
    }

    private void verifierReposPossible(Partie partie) {
        if (partie.estEnCombat()) {
            throw new ErreurJeu(CodeErreur.ACTION_INTERDITE_EN_COMBAT, "Impossible de se reposer pendant un combat");
        }
        if (partie.estTerminee()) {
            throw new ErreurJeu(CodeErreur.PARTIE_TERMINEE, "La partie est terminée : le groupe ne peut plus se reposer");
        }
    }

    private EtatRepos restaurer(Heros heros) {
        heros.setPvActuels(heros.getPvMax());
        heros.setMagieActuelle(heros.getMagieMax());
        heros.getEffetsActifs().clear();
        return new EtatRepos(heros.getId(), heros.getNom(), heros.getPvActuels(), heros.getMagieActuelle());
    }
}
