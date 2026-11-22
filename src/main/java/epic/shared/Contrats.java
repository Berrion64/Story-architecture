package epic.shared;

/**
 * Contrats d'interface de l'étape 0 (version mock : à remplacer par le vrai code de A).
 */
public final class Contrats {
    private Contrats() {}

    /** Modificateur de caractéristique (§3 du PDF) : (valeur - 10) / 2, arrondi vers le bas. */
    public static int getModificateur(int valeur) {
        return Math.floorDiv(valeur - 10, 2);
    }
}
