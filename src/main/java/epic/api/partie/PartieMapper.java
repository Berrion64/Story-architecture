package epic.api.partie;

import epic.application.partie.PartieOutput;

final class PartieMapper {

    private PartieMapper() {}

    static PartieResponse versReponse(PartieOutput output) {
        return new PartieResponse(
                output.id(),
                output.mode(),
                output.state(),
                output.inCombat(),
                output.heroes()
                        .stream()
                        .map(PartieMapper::versHeros)
                        .toList()
        );
    }

    private static PartieResponse.HeroResponse versHeros(
            PartieOutput.HeroOutput hero
    ) {
        return new PartieResponse.HeroResponse(
                hero.id(),
                hero.playerId(),
                hero.name(),
                hero.level(),
                hero.experience(),
                versPoints(hero.hitPoints()),
                versPoints(hero.magicPoints())
        );
    }

    private static PartieResponse.Points versPoints(
            PartieOutput.Points points
    ) {
        return new PartieResponse.Points(
                points.current(),
                points.max()
        );
    }
}