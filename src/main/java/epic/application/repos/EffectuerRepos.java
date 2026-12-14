package epic.application.repos;

import epic.domain.erreur.ActionInterditeEnCombatException;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.PartieTermineeException;

import java.util.List;

public class EffectuerRepos {
    private static final String ACTION = "se reposer";

    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final Journal journal;

    public EffectuerRepos(DepotParties parties, DepotHeros herosDepot, Journal journal) {
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.journal = journal;
    }

    public List<EtatReposOutput> executer(String partieId) {
        Partie partie = parties.obtenirPartie(partieId);
        exigerReposPossible(partie);
        List<EtatReposOutput> etats = herosDepot.obtenirGroupe(partie.getGroupe()).stream().map(this::reposer).toList();
        journal.logEvenement(partie.getId(), "Le groupe prend un repos : PV et magie restaurés, effets retirés");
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

    private EtatReposOutput reposer(Heros heros) {
        heros.seReposer();
        return new EtatReposOutput(heros.getId(), heros.getNom(), heros.getPvActuels(), heros.getMagieActuelle());
    }
}
