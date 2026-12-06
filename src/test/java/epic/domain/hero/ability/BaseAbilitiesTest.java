package epic.domain.hero.ability;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BaseAbilitiesTest {
 @Test void verifiesBehavior() { assertEquals(18,new BaseAbilities(18,3,3,3,3,3).score(Ability.STRENGTH)); assertThrows(IllegalArgumentException.class,()->new BaseAbilities(2,3,3,3,3,3)); assertThrows(IllegalArgumentException.class,()->new BaseAbilities(19,3,3,3,3,3)); }
}
