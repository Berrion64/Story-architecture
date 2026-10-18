package com.rpg.domaine.joueur;

import com.rpg.domaine.exception.JoueurInvalideException;
import com.rpg.domaine.heros.Heros;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Joueur {

    private UUID id;
    private String pseudo;
    private List<Heros> heros;

    public Joueur(String pseudo) {
        if (pseudo == null || pseudo.trim().isEmpty()) {
            throw new JoueurInvalideException("Le pseudo du joueur ne peut pas être vide");
        }
        this.id = UUID.randomUUID();
        this.pseudo = pseudo.trim();
        this.heros = new ArrayList<>();
    }

    // Associer un héros créé à ce joueur
    public void ajouterHeros(Heros nouveauHeros) {
        if (nouveauHeros == null) {
            throw new JoueurInvalideException("Le héros ne peut pas être null");
        }
        if (heros.contains(nouveauHeros)) {
            throw new JoueurInvalideException("Ce héros est déjà associé au joueur");
        }
        this.heros.add(nouveauHeros);
    }

    public UUID getId() {
        return id;
    }

    public String getPseudo() {
        return pseudo;
    }

    public List<Heros> getHeros() {
        return heros;
    }

    public int getNombreHeros() {
        return heros.size();
    }

    // TODO: La sélection de héros pour rejoindre un lobby sera implémentée lors de la phase Lobby
    // TODO: La sauvegarde en mémoire entre les requêtes sera liée au contrôleur plus tard
}
