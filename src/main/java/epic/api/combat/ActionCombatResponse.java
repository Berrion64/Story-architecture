package epic.api.combat;

public record ActionCombatResponse(
        boolean successful,
        String message,
        int value,
        CombatResponse combat
) {}