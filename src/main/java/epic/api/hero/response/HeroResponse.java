package epic.api.hero.response;

import java.util.Map;

public record HeroResponse(
        String id,
        String playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        Map<String, Score> abilities,
        Points hitPoints,
        Points magicPoints,
        String initialWeaponId,
        String initialArmorId
) {
    public record Score(int value, int modifier) {}

    public record Points(int current, int max) {}
}
