package epic.repos;

import epic.journal.Journal;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.modele.PartieTermineeException;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.shared.ActionInterditeEnCombatException;

import java.util.List;

public class ServiceRepos {
    private static final String ACTION = "se reposer";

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
        exigerReposPossible(partie);
        List<EtatRepos> etats = herosDepot.obtenirGroupe(partie.getGroupe()).stream().map(this::reposer).toList();
        journal.logEvenement(partieId, "Le groupe prend un repos : PV et magie restaurés, effets retirés");
        return etats;
    }

    private static void exigerReposPossible(Partie partie) {
        if (partie.estEnCombat()) {
            throw new ActionInterditeEnCombatException(ACTION);
        }
        if (partie.estTerminee()) {
            throw new PartieTermineeException(ACTION);
        }
    }

    private EtatRepos reposer(Heros heros) {
        heros.seReposer();
        return new EtatRepos(heros.getId(), heros.getNom(), heros.getPvActuels(), heros.getMagieActuelle());
    }
}
