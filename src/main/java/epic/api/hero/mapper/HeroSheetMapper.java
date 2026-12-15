package epic.api.hero.mapper;

import epic.api.hero.request.HeroCreationRequest;
import epic.api.hero.response.HeroSheetResponse;
import epic.api.hero.response.HeroSummaryResponse;
import epic.application.hero.creation.CreateHeroCommand;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.species.Species;
import epic.domain.heros.IdentifiantsCatalogue;
import epic.domain.heros.Objet;
import epic.domain.player.identity.PlayerId;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class HeroSheetMapper {

    public CreateHeroCommand toCommand(PlayerId owner, HeroCreationRequest request) {
        HeroCreationRequest.Abilities chosen = request.abilities();

        return new CreateHeroCommand(
                owner,
                request.name(),
                Species.valueOf(request.species()),
                HeroClass.valueOf(request.heroClass()),
                new BaseAbilities(
                        chosen.strength(),
                        chosen.dexterity(),
                        chosen.constitution(),
                        chosen.intelligence(),
                        chosen.wisdom(),
                        chosen.charisma()
                )
        );
    }

    public HeroSheetResponse toSheet(Hero hero) {
        Map<String, HeroSheetResponse.Ability> abilities = new LinkedHashMap<>();

        for (Ability ability : Ability.values()) {
            abilities.put(
                    ability.name().toLowerCase(Locale.ROOT),
                    new HeroSheetResponse.Ability(
                            hero.getAbilities().score(ability).value(),
                            hero.getModifier(ability)
                    )
            );
        }

        return new HeroSheetResponse(
                hero.getId().toString(),
                hero.getOwnerId().toString(),
                hero.getName().value(),
                hero.getSpecies().name(),
                hero.getHeroClass().name(),
                hero.getLevel(),
                hero.getExperience(),
                abilities,
                new HeroSheetResponse.Points(
                        hero.getHitPoints().current(),
                        hero.getHitPoints().max()
                ),
                new HeroSheetResponse.Points(
                        hero.getMagicPoints().current(),
                        hero.getMagicPoints().max()
                ),
                hero.armeEquipee().map(this::toItem).orElse(null),
                hero.armureEquipee().map(this::toItem).orElse(null),
                hero.objets().stream().map(this::toItem).toList()
        );
    }

    public HeroSummaryResponse toSummary(Hero hero) {
        return new HeroSummaryResponse(
                hero.getId().toString(),
                hero.getName().value(),
                hero.getSpecies().name(),
                hero.getHeroClass().name(),
                hero.getLevel()
        );
    }

    private HeroSheetResponse.Item toItem(Objet objet) {
        return new HeroSheetResponse.Item(IdentifiantsCatalogue.equipmentIdDe(objet.cle()), objet.nom());
    }
}
