package epic.domain.heros;

import java.util.regex.Pattern;

public record NomHeros(String valeur) {
    private static final Pattern LETTRES_ET_ESPACES_SANS_ESPACE_AUX_BOUTS =
            Pattern.compile("\\p{L}[\\p{L} ]{0,28}\\p{L}");

    public NomHeros {
        if (valeur == null || !LETTRES_ET_ESPACES_SANS_ESPACE_AUX_BOUTS.matcher(valeur).matches()) {
            throw new NomHerosInvalideException(valeur);
        }
    }

    @Override public String toString() { return valeur; }
}
