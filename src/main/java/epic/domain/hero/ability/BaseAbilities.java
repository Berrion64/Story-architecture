package epic.domain.hero.ability;

import java.util.*;
public record BaseAbilities(int strength, int dexterity, int constitution, int intelligence, int wisdom, int charisma) {
 public BaseAbilities { for (int score : new int[]{strength,dexterity,constitution,intelligence,wisdom,charisma}) if(score < 3 || score > 18) throw new IllegalArgumentException("Base score must be 3 to 18"); }
 public int score(Ability ability) { return switch(ability) { case STRENGTH -> strength; case DEXTERITY -> dexterity; case CONSTITUTION -> constitution; case INTELLIGENCE -> intelligence; case WISDOM -> wisdom; case CHARISMA -> charisma; }; }
}
