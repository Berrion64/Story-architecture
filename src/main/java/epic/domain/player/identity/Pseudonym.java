package epic.domain.player.identity;

import java.util.Locale;
import java.util.regex.Pattern;

public record Pseudonym(String value) {

    private static final Pattern VALID_PATTERN = Pattern.compile("^[\\p{L}0-9_]{3,20}$");

    public Pseudonym {
        if (value == null || !VALID_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Pseudonym must contain 3 to 20 letters, digits, or underscores"
            );
        }
    }

    public String uniquenessKey() {
        return value.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return value;
    }
}
