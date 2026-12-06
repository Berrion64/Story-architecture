package epic.domain.hero.creation;

import java.util.*;
public record InitialEquipment(String weaponId, Optional<String> armorId) {
 public InitialEquipment { Objects.requireNonNull(weaponId); Objects.requireNonNull(armorId); }
}
