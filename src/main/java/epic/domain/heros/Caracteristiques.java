package epic.domain.heros;

import java.util.EnumMap;
import java.util.Map;

public final class Caracteristiques {
    public static final int VALEUR_MIN = 1;
    public static final int VALEUR_MAX = 20;
    private static final int VALEUR_NEUTRE = 10;

    private final Map<Caracteristique, Integer> valeurs = new EnumMap<>(Caracteristique.class);

    public Caracteristiques(Map<Caracteristique, Integer> valeurs) {
        for (Caracteristique caracteristique : Caracteristique.values()) {
            this.valeurs.put(caracteristique, exigerValeurValide(caracteristique, valeurs.get(caracteristique)));
        }
    }

    public int modificateur(Caracteristique caracteristique) {
        return Math.floorDiv(valeurs.get(caracteristique) - VALEUR_NEUTRE, 2);
    }

    private static int exigerValeurValide(Caracteristique caracteristique, Integer valeur) {
        if (valeur == null || valeur < VALEUR_MIN || valeur > VALEUR_MAX) {
            throw new CaracteristiqueInvalideException(caracteristique, valeur);
        }
        return valeur;
    }

    @Override public boolean equals(Object autre) {
        return autre instanceof Caracteristiques caracteristiques && valeurs.equals(caracteristiques.valeurs);
    }

    @Override public int hashCode() { return valeurs.hashCode(); }
}
