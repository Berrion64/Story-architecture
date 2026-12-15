package epic.domain.hero.identity;

import java.util.Locale;

public record HeroName(String value) {

    public HeroName {
        if (value == null || !value.matches("[\\p{L}][\\p{L} ]{0,28}[\\p{L}]")) {
            throw new InvalidHeroNameException();
        }
    }

    public String uniquenessKey() {
        return value.toLowerCase(Locale.ROOT);
    }
}
