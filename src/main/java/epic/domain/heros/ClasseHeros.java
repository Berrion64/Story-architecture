package epic.domain.heros;

public enum ClasseHeros {
    GUERRIER("Guerrier", 12),
    RODEUR("Rôdeur", 10),
    MAGE("Mage", 6),
    CLERC("Clerc", 10);

    private static final int GAIN_PV_MINIMUM = 1;

    private final String nom;
    private final int pvBase;

    ClasseHeros(String nom, int pvBase) {
        this.nom = nom;
        this.pvBase = pvBase;
    }

    public String getNom() { return nom; }

    public int getPvBase() { return pvBase; }

    public int gainPvMaxParNiveau(int modificateurConstitution) {
        return Math.max(GAIN_PV_MINIMUM, pvBase / 2 + modificateurConstitution);
    }
}
