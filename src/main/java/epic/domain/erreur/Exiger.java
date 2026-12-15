package epic.domain.erreur;

public final class Exiger {
    private Exiger() {}

    public static String texte(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new ValeurRequiseException(champ);
        }
        return valeur;
    }

    public static <T> T present(T valeur, String champ) {
        if (valeur == null) {
            throw new ValeurRequiseException(champ);
        }
        return valeur;
    }
}
