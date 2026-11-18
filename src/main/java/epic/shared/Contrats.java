package epic.shared;

/** Contrats d'interface (étape 0.2). Versions mock : remplacer par le vrai code des autres. */
public final class Contrats {
    private Contrats() {}

    /** Fourni par A. Mock = règle standard. */
    public static int getModificateur(int valeur) { return Math.floorDiv(valeur - 10, 2); }
}
