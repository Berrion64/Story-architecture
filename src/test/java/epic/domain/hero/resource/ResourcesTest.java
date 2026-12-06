package epic.domain.hero.resource;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ResourcesTest {
 @Test void verifiesBehavior() { assertEquals(new HitPoints(15,15),HitPoints.full(12,3)); assertEquals(new HitPoints(1,1),HitPoints.full(1,-4)); assertEquals(new MagicPoints(0,0),MagicPoints.full(0)); assertThrows(IllegalArgumentException.class,()->new MagicPoints(-1,10)); assertThrows(IllegalArgumentException.class,()->new HitPoints(11,10)); }
}
