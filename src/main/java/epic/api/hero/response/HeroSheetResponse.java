package epic.api.hero.response;

import java.util.List;
import java.util.Map;

public record HeroSheetResponse(
        String id,
        String playerId,
        String name,
        String species,
        String heroClass,
        int level,
        int experience,
        Map<String, Ability> abilities,
        Points hitPoints,
        Points magicPoints,
        Item weapon,
        Item armor,
        List<Item> inventory
) {
    public record Ability(int score, int modifier) {}

    public record Points(int current, int max) {}

    public record Item(String id, String name) {}
}
