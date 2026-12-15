package epic.api.combat;

import java.util.List;

public record ActionCombatRequest(
        String type,
        String targetId,
        String spellName,
        List<String> targetIds
) {}