package epic.application.combat;

import java.util.List;

public record CombatOutput(
        String gameId,
        String encounterId,
        String state,
        int round,
        String activeParticipantId,
        String winner,
        List<String> initiativeOrder,
        List<ParticipantOutput> participants
) {
    public record ParticipantOutput(
            String id,
            String name,
            String team,
            int hitPoints,
            int armorClass,
            boolean alive
    ) {
    }
}