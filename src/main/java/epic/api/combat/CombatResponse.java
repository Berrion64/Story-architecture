package epic.api.combat;

import java.util.List;

public record CombatResponse(
        String gameId,
        String encounterId,
        String state,
        int round,
        String activeParticipantId,
        String winner,
        List<String> initiativeOrder,
        List<ParticipantResponse> participants
) {
    public record ParticipantResponse(
            String id,
            String name,
            String team,
            int hitPoints,
            int armorClass,
            boolean alive
    ) {
    }
}