package epic.api.hero.request;

import epic.domain.hero.species.Species;
import epic.domain.hero.heroClass.HeroClass;
public record CreateHeroRequest(String name,Species species,HeroClass heroClass,Integer strength,Integer dexterity,Integer constitution,Integer intelligence,Integer wisdom,Integer charisma) {}
