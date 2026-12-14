package epic.hero.api;

import epic.hero.application.CreateHeroCommand;
import epic.hero.application.GetHeroQuery;
import epic.hero.application.HeroOutput;
import epic.hero.application.HeroSummaryOutput;
import epic.hero.domain.HeroId;
import epic.hero.domain.PlayerId;
import java.util.List;

final class HeroMapper {
    private HeroMapper() {}

    static CreateHeroCommand toCommand(PlayerId owner, CreateHeroRequest request) {
        return new CreateHeroCommand(
                owner,
                request.name(),
                request.species(),
                request.heroClass(),
                new CreateHeroCommand.Abilities(
                        request.abilities().strength(),
                        request.abilities().dexterity(),
                        request.abilities().constitution(),
                        request.abilities().intelligence(),
                        request.abilities().wisdom(),
                        request.abilities().charisma()));
    }

    static GetHeroQuery toQuery(PlayerId caller, String heroId) {
        return new GetHeroQuery(caller, new HeroId(heroId));
    }

    static HeroResponse toResponse(HeroOutput hero) {
        return new HeroResponse(
                hero.id(),
                hero.playerId(),
                hero.name(),
                hero.species(),
                hero.heroClass(),
                hero.level(),
                hero.experience(),
                toResponse(hero.abilities()),
                new HeroResponse.HitPoints(hero.hitPoints().current(), hero.hitPoints().max()),
                toResponse(hero.weapon()),
                toResponse(hero.armor()),
                hero.inventory().stream().map(HeroMapper::toResponse).toList());
    }

    static List<HeroSummaryResponse> toSummaryResponses(List<HeroSummaryOutput> heroes) {
        return heroes.stream().map(HeroMapper::toResponse).toList();
    }

    private static HeroSummaryResponse toResponse(HeroSummaryOutput hero) {
        return new HeroSummaryResponse(hero.id(), hero.name(), hero.species(), hero.heroClass(), hero.level());
    }

    private static HeroResponse.Abilities toResponse(HeroOutput.Abilities abilities) {
        return new HeroResponse.Abilities(
                toResponse(abilities.strength()),
                toResponse(abilities.dexterity()),
                toResponse(abilities.constitution()),
                toResponse(abilities.intelligence()),
                toResponse(abilities.wisdom()),
                toResponse(abilities.charisma()));
    }

    private static HeroResponse.Ability toResponse(HeroOutput.Ability ability) {
        return new HeroResponse.Ability(ability.score(), ability.modifier());
    }

    private static HeroResponse.Equipment toResponse(HeroOutput.Equipment equipment) {
        return equipment == null ? null : new HeroResponse.Equipment(equipment.id(), equipment.name());
    }
}
