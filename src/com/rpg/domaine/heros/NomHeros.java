package com.rpg.domaine.heros;

import com.rpg.domaine.exception.NomHerosInvalideException;

public class NomHeros {

    private String valeur;

    public NomHeros(String valeur) {
        if (valeur == null) {
            throw new NomHerosInvalideException("Le nom ne peut pas être null");
        }

        // Règle : entre 2 et 30 caractères
        if (valeur.length() < 2 || valeur.length() > 30) {
            throw new NomHerosInvalideException("Le nom doit contenir entre 2 et 30 caractères");
        }

        // Règle : pas d'espace au début ou à la fin
        if (valeur.startsWith(" ") || valeur.endsWith(" ")) {
            throw new NomHerosInvalideException("Le nom ne peut pas commencer ou finir par un espace");
        }

        // Règle : uniquement des lettres et des espaces
        for (char c : valeur.toCharArray()) {
            if (!Character.isLetter(c) && c != ' ') {
                throw new NomHerosInvalideException("Le nom ne peut contenir que des lettres et des espaces");
            }
        }

        // TODO: La vérification de l'unicité dans tout le système sera complétée plus tard avec le stockage

        this.valeur = valeur;
    }

    public String getValeur() {
        return valeur;
    }

    @Override
    public String toString() {
        return valeur;
    }
}
