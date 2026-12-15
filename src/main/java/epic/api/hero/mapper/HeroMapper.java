package epic.api.hero.mapper;

import epic.api.hero.response.HeroResponse;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.Objet;

import java.util.LinkedHashMap;
import java.util.Locale;

public final class HeroMapper {

    public HeroResponse map(Hero hero) {
        var scores = new LinkedHashMap<String, HeroResponse.Score>();

        for (Ability ability : Ability.values()) {
            scores.put(
                    ability.name().toLowerCase(Locale.ROOT),
                    new HeroResponse.Score(
                            hero.getAbilities().score(ability).value(),
                            hero.getModifier(ability)
                    )
            );
        }

        var hp = hero.getHitPoints();
        var mp = hero.getMagicPoints();
        var equipment = hero.getInitialEquipment();

        return new HeroResponse(
                hero.getId().toString(),
                hero.getOwnerId().toString(),
                hero.getName().value(),
                hero.getSpecies().name(),
                hero.getHeroClass().name(),
                hero.getLevel(),
                hero.getExperience(),
                scores,
                new HeroResponse.Points(hp.current(), hp.max()),
                new HeroResponse.Points(mp.current(), mp.max()),
                equipment.weaponId(),
                equipment.armorId().orElse(null),
                hero.armeEquipee()
                        .map(this::mapEquipment)
                        .orElse(null),
                hero.armureEquipee()
                        .map(this::mapEquipment)
                        .orElse(null),
                hero.objets().stream()
                        .map(this::mapEquipment)
                        .toList()
        );
    }

    private HeroResponse.Equipment mapEquipment(Objet objet) {
        return new HeroResponse.Equipment(
                objet.id(),
                objet.nom()
        );
    }
}