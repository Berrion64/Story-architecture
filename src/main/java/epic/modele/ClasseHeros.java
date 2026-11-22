package epic.modele;

/**
 * Les quatre classes de la première version (§5 du PDF).
 * Mock de l'étape 0 : A complète (magie, aptitude dominante, capacités). E n'utilise que {@code pvBase}.
 */
public enum ClasseHeros {
    GUERRIER("Guerrier", 12),
    RODEUR("Rôdeur", 10),
    MAGE("Mage", 6),
    CLERC("Clerc", 10);

    private final String nom;
    private final int pvBase;

    ClasseHeros(String nom, int pvBase) {
        this.nom = nom;
        this.pvBase = pvBase;
    }

    public String getNom() { return nom; }

    /** Points de vie de base de la classe (tableau du §5). */
    public int getPvBase() { return pvBase; }
}
