package epic.application.combat;

import combat.domain.Combat;
import combat.domain.EtatCombat;
import combat.domain.Participant;
import epic.domain.partie.Partie;

public final class CombatOutputAssembler {

    public CombatOutput construire(
            Partie partie,
            Combat combat
    ) {
        String participantActif =
                combat.getEtat() == EtatCombat.EN_COURS
                        ? combat.getParticipantActif().getId()
                        : null;

        String gagnant =
                combat.getEquipeGagnante() == null
                        ? null
                        : combat.getEquipeGagnante().name();

        return new CombatOutput(
                partie.getId(),
                partie.getRencontreActuelleId().orElse(null),
                combat.getEtat().name(),
                combat.getRoundActuel(),
                participantActif,
                gagnant,
                combat.getOrdreInitiative()
                        .stream()
                        .map(Participant::getId)
                        .toList(),
                combat.getParticipants()
                        .stream()
                        .map(this::convertir)
                        .toList()
        );
    }

    private CombatOutput.ParticipantOutput convertir(
            Participant participant
    ) {
        return new CombatOutput.ParticipantOutput(
                participant.getId(),
                participant.getNom(),
                participant.getEquipe().name(),
                participant.getPointsDeVieActuels(),
                participant.getClasseArmure(),
                participant.estCapableDeCombattre()
        );
    }
}