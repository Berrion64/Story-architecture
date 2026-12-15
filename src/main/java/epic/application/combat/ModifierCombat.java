package epic.application.combat;

import combat.domain.ActionCombat;
import combat.domain.Combat;
import combat.domain.EtatCombat;
import combat.domain.HerosParticipant;
import combat.domain.ResultatAction;
import epic.application.partie.AutorisationPartie;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.CombatIntrouvableException;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;

public final class ModifierCombat {

    private final DepotParties parties;
    private final AutorisationPartie autorisation;
    private final GestionToursCombat tours;
    private final CombatOutputAssembler assembler =
            new CombatOutputAssembler();

    public record ActionOutput(
            boolean successful,
            String message,
            int value,
            CombatOutput combat
    ) {}

    public ModifierCombat(
            DepotParties parties,
            HeroRepository heroes,
            GestionToursCombat tours
    ) {
        this.parties = parties;
        this.autorisation = new AutorisationPartie(parties, heroes);
        this.tours = tours;
    }

    public ActionOutput executerAction(
            String partieId,
            PlayerId joueurId,
            ActionCombat action
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        synchronized (partie) {
            Combat combat = obtenirCombat(partie);
            HerosParticipant actif = verifierTour(combat, joueurId);

            ResultatAction resultat;

            try {
                resultat = combat.executerActionPrincipale(
                        actif.getId(),
                        action
                );
            } catch (IllegalStateException e) {
                throw new ActionCombatInterditeException(e.getMessage());
            } catch (IllegalArgumentException e) {
                throw new ActionCombatInvalideException(e.getMessage());
            }

            tours.actualiserPartie(partie, combat);

            return new ActionOutput(
                    resultat.estReussie(),
                    resultat.getMessage(),
                    resultat.getValeur(),
                    assembler.construire(partie, combat)
            );
        }
    }

    public CombatOutput terminerTour(
            String partieId,
            PlayerId joueurId
    ) {
        autorisation.verifier(joueurId, partieId);

        Partie partie = parties.obtenirPartie(partieId);

        synchronized (partie) {
            Combat combat = obtenirCombat(partie);

            verifierTour(combat, joueurId);

            combat.passerAuTourSuivant();

            tours.jouerToursCreatures(partie, combat);

            return assembler.construire(partie, combat);
        }
    }

    private Combat obtenirCombat(Partie partie) {
        Combat combat = partie.getCombat()
                .orElseThrow(() ->
                        new CombatIntrouvableException(partie.getId())
                );

        if (combat.getEtat() != EtatCombat.EN_COURS) {
            throw new ActionCombatInterditeException(
                    "Le combat est terminé."
            );
        }

        return combat;
    }

    private HerosParticipant verifierTour(
            Combat combat,
            PlayerId joueurId
    ) {
        if (!(combat.getParticipantActif()
                instanceof HerosParticipant heros)) {
            throw new ActionCombatInterditeException(
                    "Ce n'est pas le tour d'un héros."
            );
        }

        if (!heros.getHeros().getOwnerId().equals(joueurId)) {
            throw new ForbiddenActionException(
                    "Cannot play another player's turn"
            );
        }

        return heros;
    }
}