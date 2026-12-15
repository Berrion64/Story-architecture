package epic.application.combat;

import combat.domain.ActionCombat;
import combat.domain.Combat;
import combat.domain.EtatCombat;
import combat.domain.HerosParticipant;
import combat.domain.ResultatAction;
import combat.domain.ResultatAttaque;
import combat.domain.Participant;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.De;
import epic.domain.heros.PotionSoin;
import java.util.UUID;
import epic.application.partie.AutorisationPartie;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.partie.CombatIntrouvableException;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;

public final class ModifierCombat {

    private final DepotParties parties;
    private final HeroRepository heroes;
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
        this.heroes = heroes;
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

    public record AttaqueHerosOutput(
            String attackerId, String targetId, int roll, int attackTotal,
            int targetArmorClass, String outcome, int damage,
            int targetCurrentHp, int targetMaxHp, boolean targetDefeated,
            int experienceGained, String itemGained, String gameState
    ) {}

    /** Cas d'utilisation H9 : attaque d'un héros allié pendant le tour actif. */
    public AttaqueHerosOutput attaquerHeros(
            String attackerId, String targetId, PlayerId joueurId
    ) {
        if (attackerId == null || attackerId.isBlank()
                || targetId == null || targetId.isBlank()) {
            throw new ActionCombatInvalideException("L'identifiant du héros et celui de la cible sont obligatoires.");
        }
        if (attackerId.equals(targetId)) {
            throw new ActionCombatInvalideException("Un héros ne peut pas s'attaquer lui-même.");
        }

        Partie partie = parties.trouverPartieDuHeros(attackerId)
                .orElseThrow(() -> new ActionCombatInvalideException("L'attaquant n'appartient à aucune partie."));
        autorisation.verifier(joueurId, partie.getId());

        synchronized (partie) {
            Combat combat = obtenirCombat(partie);
            HerosParticipant actif = verifierTour(combat, joueurId);
            if (!actif.getId().equals(attackerId)) {
                throw new ActionCombatInterditeException("Le héros indiqué n'est pas le héros actif.");
            }

            Participant participantCible = combat.getParticipants().stream()
                    .filter(p -> p.getId().equals(targetId))
                    .findFirst()
                    .orElseThrow(() -> new ActionCombatInvalideException("La cible n'appartient pas à cette partie."));
            if (!(participantCible instanceof HerosParticipant cible)) {
                throw new ActionCombatInvalideException("H9 permet de cibler un autre héros de la partie.");
            }

            int classeArmure = cible.getClasseArmure();
            ResultatAttaque resultat;
            try {
                resultat = combat.executerAttaqueHerosAllie(attackerId, targetId);
            } catch (IllegalStateException e) {
                throw new ActionCombatInterditeException(e.getMessage());
            } catch (IllegalArgumentException e) {
                throw new ActionCombatInvalideException(e.getMessage());
            }

            Hero attaquant = actif.getHeros();
            Hero herosCible = cible.getHeros();
            int xp = 0;
            String objetGagne = null;
            if (herosCible.isIncapacitated()) {
                xp = attaquant.awardEliminationExperience();
                if (attaquant.nombreObjets() < epic.domain.heros.Inventaire.CAPACITE_MAX) {
                    PotionSoin potion = new PotionSoin(
                            "obj-" + UUID.randomUUID(), "potion_soin",
                            "Potion de soin", new De(2, 4, 2)
                    );
                    attaquant.ajouterObjet(potion);
                    objetGagne = potion.id();
                }
            }
            heroes.save(attaquant);
            heroes.save(herosCible);
            tours.actualiserPartie(partie, combat);

            String outcome = resultat.estCritique() ? "CRITICAL_HIT"
                    : resultat.getResultatDe() == 1 ? "CRITICAL_MISS"
                    : resultat.estReussie() ? "HIT" : "MISS";
            return new AttaqueHerosOutput(
                    attackerId, targetId, resultat.getResultatDe(),
                    resultat.getTotalAttaque(), classeArmure, outcome,
                    resultat.getDegats(), herosCible.getHitPoints().current(),
                    herosCible.getHitPoints().max(), herosCible.isIncapacitated(),
                    xp, objetGagne, combat.getEtat() == EtatCombat.TERMINE ? "FINISHED" : "IN_PROGRESS"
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