package com.rpg.domaine.heros;

public enum Classe {
    GUERRIER("Guerrier", 12, 0, "Épée longue", "Armure de mailles", "Force"),
    RODEUR("Rôdeur", 10, 0, "Arc", "Armure de cuir", "Dextérité"),
    MAGE("Mage", 6, 10, "Bâton", "Sans armure", "Intelligence"),
    CLERC("Clerc", 10, 8, "Masse", "Armure de mailles", "Sagesse");

    private final String nom;
    private final int pvBase;
    private final int magieBase;
    private final String armeInitiale;
    private final String armureInitiale;
    private final String aptitudeDominante;

    Classe(String nom, int pvBase, int magieBase, String armeInitiale,
           String armureInitiale, String aptitudeDominante) {
        this.nom = nom;
        this.pvBase = pvBase;
        this.magieBase = magieBase;
        this.armeInitiale = armeInitiale;
        this.armureInitiale = armureInitiale;
        this.aptitudeDominante = aptitudeDominante;
    }

    public int calculerPvMaxInitial(int modificateurConstitution) {
        int total = this.pvBase + modificateurConstitution;
        return Math.max(1, total);
    }

    public boolean peutUtiliserArme(String arme) {
        if (arme == null) return false;
        return switch (this) {
            case GUERRIER -> true; // Armes de mêlée
            case RODEUR -> arme.equals("Arc") || arme.equals("Dague") || arme.equals("Épée longue");
            case MAGE -> arme.equals("Bâton") || arme.equals("Dague");
            case CLERC -> arme.equals("Masse") || arme.equals("Bâton");
        };
    }

    public String getNom() { return nom; }
    public int getPvBase() { return pvBase; }
    public int getMagieBase() { return magieBase; }
    public String getArmeInitiale() { return armeInitiale; }
    public String getArmureInitiale() { return armureInitiale; }
    public String getAptitudeDominante() { return aptitudeDominante; }
}
