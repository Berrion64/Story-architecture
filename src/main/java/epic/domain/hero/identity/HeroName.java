package epic.domain.hero.identity;

import java.util.Locale;

public record HeroName(String value) {

    public HeroName {
        if (value == null || !value.matches("[\\p{L}][\\p{L} ]{0,28}[\\p{L}]")) {
            throw new IllegalArgumentException(
                    "Hero name must contain 2 to 30 letters or spaces, without outer spaces"
            );
        }
    }

    public String uniquenessKey() {
        return value.toLowerCase(Locale.ROOT);
    }
}
