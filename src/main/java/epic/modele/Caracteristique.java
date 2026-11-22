package epic.modele;

/** Les six caractéristiques classiques (§3 du PDF). */
public enum Caracteristique {
    FORCE("Force"),
    DEXTERITE("Dextérité"),
    CONSTITUTION("Constitution"),
    INTELLIGENCE("Intelligence"),
    SAGESSE("Sagesse"),
    CHARISME("Charisme");

    private final String nom;

    Caracteristique(String nom) { this.nom = nom; }

    public String getNom() { return nom; }
}
