package epic.domain.hero.identity;

import java.util.*;
public record HeroId(UUID value) {
 public HeroId { Objects.requireNonNull(value); }
 public static HeroId generate() { return new HeroId(UUID.randomUUID()); }
 public static HeroId from(String value) { return new HeroId(UUID.fromString(value)); }
 public String toString() { return value.toString(); }
}
