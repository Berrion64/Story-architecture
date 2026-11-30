package com.rpg.lobby.domain;

public class HerosMock {
    private final String id;
    private final String nom;
    private int pvActuels;
    private final int pvMax;

    public HerosMock(String id, String nom, int pvMax) {
        if (id == null || id.isBlank() || nom == null || nom.isBlank() || pvMax <= 0) {
            throw new IllegalArgumentException("Héros invalide");
        }
        this.id = id;
        this.nom = nom;
        this.pvMax = pvMax;
        this.pvActuels = pvMax;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getPvActuels() {
        return pvActuels;
    }

    public int getPvMax() {
        return pvMax;
    }

    public void setPvActuels(int pvActuels) {
        this.pvActuels = Math.max(0, Math.min(pvActuels, pvMax));
    }

    public boolean estHorsCombat() {
        return pvActuels <= 0;
    }
}
