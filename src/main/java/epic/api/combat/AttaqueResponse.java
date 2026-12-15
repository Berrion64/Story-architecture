package epic.api.combat;

import epic.application.combat.ModifierCombat;

public record AttaqueResponse(
        String attackerId, String targetId, int roll, int attackTotal,
        int targetArmorClass, String outcome, int damage,
        HitPointsResponse targetHitPoints, boolean targetDefeated,
        int experienceGained, ItemGainedResponse itemGained, String gameState
) {
    public static AttaqueResponse de(ModifierCombat.AttaqueHerosOutput r) {
        return new AttaqueResponse(r.attackerId(), r.targetId(), r.roll(),
                r.attackTotal(), r.targetArmorClass(), r.outcome(), r.damage(),
                new HitPointsResponse(r.targetCurrentHp(), r.targetMaxHp()),
                r.targetDefeated(), r.experienceGained(),
                r.itemGained() == null ? null : new ItemGainedResponse(r.itemGained(), "Potion de soin"),
                r.gameState());
    }
    public record HitPointsResponse(int current, int max) {}
    public record ItemGainedResponse(String id, String name) {}
}
