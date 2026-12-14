package epic.application.repos;

import epic.application.inventaire.RechercheHero;
import epic.domain.erreur.ActionInterditeEnCombatException;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.PartieTermineeException;
import combat.domain.Combat;
import combat.domain.HerosParticipant;

import java.util.List;

public class EffectuerRepos {

    private static final String ACTION = "se reposer";

    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final RechercheHero rechercheHero;
    private final Journal journal;

    public EffectuerRepos(
            DepotParties parties,
            DepotHeros herosDepot,
            Journal journal
    ) {
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.rechercheHero = null;
        this.journal = journal;
    }

    public EffectuerRepos(
            DepotParties parties,
            HeroRepository heroes,
            Journal journal
    ) {
        this.parties = parties;
        this.herosDepot = null;
        this.rechercheHero = new RechercheHero(heroes);
        this.journal = journal;
    }

    public List<EtatReposOutput> executer(String partieId) {
        Partie partie = parties.obtenirPartie(partieId);

        exigerReposPossible(partie);

        List<EtatReposOutput> etats;

        if (rechercheHero != null) {
            List<Hero> groupe = partie.getGroupe().stream()
                    .map(rechercheHero::obtenir)
                    .toList();

            etats = groupe.stream()
                    .map(this::reposer)
                    .toList();

            retirerEffetsTemporaires(partie);
        } else {
            etats = herosDepot.obtenirGroupe(partie.getGroupe())
                    .stream()
                    .map(this::reposer)
                    .toList();
        }

        journal.logEvenement(
                partie.getId(),
                "Le groupe prend un repos : PV et magie restaurés, effets retirés"
        );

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

        return new EtatReposOutput(
                heros.getId(),
                heros.getNom(),
                heros.getPvActuels(),
                heros.getMagieActuelle()
        );
    }

    private EtatReposOutput reposer(Hero hero) {
        hero.rest();

        return new EtatReposOutput(
                hero.getId().toString(),
                hero.getName().value(),
                hero.getHitPoints().current(),
                hero.getMagicPoints().current()
        );
    }

    private void retirerEffetsTemporaires(Partie partie) {
        partie.getCombat()
                .map(Combat::getParticipants)
                .orElseGet(List::of)
                .stream()
                .filter(HerosParticipant.class::isInstance)
                .map(HerosParticipant.class::cast)
                .forEach(HerosParticipant::retirerTousLesEffets);
    }
}