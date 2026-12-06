package epic.domain.hero.species;

import epic.domain.hero.ability.*;
import java.util.*;
import static epic.domain.hero.ability.Ability.*;
public enum Species {
 HUMAN(Map.of(STRENGTH,1,DEXTERITY,1,CONSTITUTION,1,INTELLIGENCE,1,WISDOM,1,CHARISMA,1)),
 ELF(Map.of(DEXTERITY,2,INTELLIGENCE,1)), DWARF(Map.of(CONSTITUTION,2,STRENGTH,1)), ORC(Map.of(STRENGTH,2,CONSTITUTION,1,INTELLIGENCE,-1));
 private final Map<Ability,Integer> bonuses;
 Species(Map<Ability,Integer> bonuses) { this.bonuses = bonuses; }
 public Abilities applyTo(BaseAbilities base) {
  Map<Ability,AbilityScore> scores = new EnumMap<>(Ability.class);
  for(Ability ability: Ability.values()) scores.put(ability,new AbilityScore(Math.min(20,base.score(ability)+bonuses.getOrDefault(ability,0))));
  return new Abilities(scores);
 }
}
