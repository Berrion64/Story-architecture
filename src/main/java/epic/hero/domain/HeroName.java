package epic.hero.domain;

import java.text.Normalizer;
import java.util.Locale;

public record HeroName(String value) {
    public static final int MINIMUM_LENGTH = 2;
    public static final int MAXIMUM_LENGTH = 30;
    private static final char SPACE = ' ';

    public HeroName {
        String normalized = value == null ? null : Normalizer.normalize(value, Normalizer.Form.NFC);
        if (!isValid(normalized)) {
            throw new InvalidHeroNameException(value);
        }
        value = normalized;
    }

    public boolean isSameAs(HeroName other) {
        return uniquenessKey().equals(other.uniquenessKey());
    }

    private String uniquenessKey() {
        return value.toLowerCase(Locale.ROOT);
    }

    private static boolean isValid(String name) {
        return name != null && hasValidLength(name) && hasOnlyLettersAndSpaces(name) && !startsOrEndsWithSpace(name);
    }

    private static boolean hasValidLength(String name) {
        int length = name.codePointCount(0, name.length());
        return length >= MINIMUM_LENGTH && length <= MAXIMUM_LENGTH;
    }

    private static boolean hasOnlyLettersAndSpaces(String name) {
        return name.codePoints().allMatch(codePoint -> Character.isLetter(codePoint) || codePoint == SPACE);
    }

    private static boolean startsOrEndsWithSpace(String name) {
        return name.charAt(0) == SPACE || name.charAt(name.length() - 1) == SPACE;
    }
}
