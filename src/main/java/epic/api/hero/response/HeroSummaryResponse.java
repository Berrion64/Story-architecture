package epic.api.hero.response;

public record HeroSummaryResponse(
        String id,
        String name,
        String species,
        String heroClass,
        int level
) {}
