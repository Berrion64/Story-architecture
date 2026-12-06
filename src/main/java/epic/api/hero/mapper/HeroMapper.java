package epic.api.hero.mapper;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.ability.Ability;
import epic.api.hero.response.HeroResponse;
import java.util.*;
public final class HeroMapper {
 public HeroResponse map(Hero hero){var scores=new LinkedHashMap<String,HeroResponse.Score>(); for(Ability ability:Ability.values()) scores.put(ability.name().toLowerCase(Locale.ROOT),new HeroResponse.Score(hero.getAbilities().score(ability).value(),hero.getModifier(ability))); var hp=hero.getHitPoints(); var mp=hero.getMagicPoints(); var equipment=hero.getInitialEquipment(); return new HeroResponse(hero.getId().toString(),hero.getOwnerId().toString(),hero.getName().value(),hero.getSpecies().name(),hero.getHeroClass().name(),hero.getLevel(),hero.getExperience(),scores,new HeroResponse.Points(hp.current(),hp.max()),new HeroResponse.Points(mp.current(),mp.max()),equipment.weaponId(),equipment.armorId().orElse(null));}
}
