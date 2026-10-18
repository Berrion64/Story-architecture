package com.rpg.domaine.heros;

public enum Espece {
    HUMAIN("Humain"),
    ELFE("Elfe"),
    NAIN("Nain"),
    ORC("Orc");

    // TODO: bonus espece

    private final String nom;

    Espece(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }
}
