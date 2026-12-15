package epic.api.combat;

import epic.application.combat.CombatOutput;

public final class CombatMapper {

    private CombatMapper() {
    }

    public static CombatResponse convertir(
            CombatOutput output
    ) {
        return new CombatResponse(
                output.gameId(),
                output.encounterId(),
                output.state(),
                output.round(),
                output.activeParticipantId(),
                output.winner(),
                output.initiativeOrder(),
                output.participants()
                        .stream()
                        .map(CombatMapper::convertirParticipant)
                        .toList()
        );
    }

    private static CombatResponse.ParticipantResponse
    convertirParticipant(
            CombatOutput.ParticipantOutput participant
    ) {
        return new CombatResponse.ParticipantResponse(
                participant.id(),
                participant.name(),
                participant.team(),
                participant.hitPoints(),
                participant.armorClass(),
                participant.alive()
        );
    }
}