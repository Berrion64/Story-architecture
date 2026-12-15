package epic.application.combat;

import combat.domain.ActionCombat;
import combat.domain.ActionType;
import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.EtatCombat;
import combat.domain.Participant;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.RencontresRemportees;

import java.util.Objects;

public final class GestionToursCombat {

    private final DepotParties parties;
    private final RencontresRemportees remportees;

    public GestionToursCombat(
            DepotParties parties,
            RencontresRemportees remportees
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.remportees = Objects.requireNonNull(remportees);
    }

    public void jouerToursCreatures(
            Partie partie,
            Combat combat
    ) {
        while (combat.getEtat() == EtatCombat.EN_COURS) {
            Participant actif = combat.getParticipantActif();

            if (actif.getEquipe() == EquipeCombat.HEROS) {
                break;
            }

            combat.executerActionPrincipale(
                    actif.getId(),
                    new ActionCombat(ActionType.ATTAQUER, null)
            );

            if (combat.getEtat() == EtatCombat.EN_COURS) {
                combat.passerAuTourSuivant();
            }
        }

        actualiserPartie(partie, combat);
    }

    public void actualiserPartie(
            Partie partie,
            Combat combat
    ) {
        if (combat.getEtat() == EtatCombat.TERMINE) {
            if (combat.getEquipeGagnante() == EquipeCombat.HEROS) {
                partie.getRencontreActuelleId()
                        .ifPresent(id ->
                                remportees.trouver(partie.getId(), id)
                        );
            } else {
                partie.terminer();
            }
        }

        parties.sauver(partie);
    }
}