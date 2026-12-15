package epic.api.partie;

import java.util.List;

public record PartieResponse(
        String id,
        String mode,
        String state,
        boolean inCombat,
        List<HeroResponse> heroes
) {
    public record HeroResponse(
            String id,
            String playerId,
            String name,
            int level,
            int experience,
            Points hitPoints,
            Points magicPoints
    ) {}

    public record Points(int current, int max) {}
}