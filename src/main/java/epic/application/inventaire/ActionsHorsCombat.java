package epic.application.inventaire;

import epic.domain.erreur.ActionInterditeEnCombatException;
import epic.domain.heros.Heros;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.hero.entity.Hero;

import java.util.Optional;

public class ActionsHorsCombat {
    private final DepotParties parties;
    private final Journal journal;

    public ActionsHorsCombat(DepotParties parties, Journal journal) {
        this.parties = parties;
        this.journal = journal;
    }

    public Optional<Partie> exigerHorsCombat(Heros heros, String action) {
        Optional<Partie> partie = parties.trouverPartieDuHeros(heros.getId());
        if (partie.filter(Partie::estEnCombat).isPresent()) {
            throw new ActionInterditeEnCombatException(action);
        }
        return partie;
    }

    public void journaliser(Optional<Partie> partie, String message) {
        partie.ifPresent(enCours -> journal.logEvenement(enCours.getId(), message));
    }

    public Optional<Partie> exigerHorsCombat(
            Hero hero,
            String action
    ) {
        Optional<Partie> partie =
                parties.trouverPartieDuHeros(
                        hero.getId().toString()
                );

        if (partie.filter(Partie::estEnCombat).isPresent()) {
            throw new ActionInterditeEnCombatException(action);
        }

        return partie;
    }
}
