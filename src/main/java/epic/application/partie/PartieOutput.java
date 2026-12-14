package epic.application.partie;

import java.util.List;

public record PartieOutput(
        String id,
        String mode,
        String state,
        boolean inCombat,
        List<HeroOutput> heroes
) {
    public record HeroOutput(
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