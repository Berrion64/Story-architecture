package com.rpg.lobby.domain;

import com.rpg.lobby.domain.exception.DejaMembreException;
import com.rpg.lobby.domain.exception.JoueurPasMembreException;
import com.rpg.lobby.domain.exception.LobbyPleinException;
import com.rpg.lobby.domain.exception.PartieDejaDemarreeException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lobby {
    public static final int CAPACITE_MAX = 4;
    private final String id;
    private final List<String> joueursPresents;
    private final Map<String, HerosMock> selectionsParJoueur;
    private EtatLobby etat;
    private String hostId;

    public Lobby(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identifiant de lobby invalide");
        }
        this.id = id;
        this.joueursPresents = new ArrayList<>();
        this.selectionsParJoueur = new HashMap<>();
        this.etat = EtatLobby.OUVERT;
    }

    public Lobby(String id, String hostId) {
        this(id);
        rejoindre(hostId);
    }

    public String getId() { return id; }
    public List<String> getJoueursPresents() { return Collections.unmodifiableList(joueursPresents); }
    public Map<String, HerosMock> getSelectionsParJoueur() { return Collections.unmodifiableMap(selectionsParJoueur); }
    public EtatLobby getEtat() { return etat; }
    public String getHostId() { return hostId; }
    public int getNombrePlacesDisponibles() { return CAPACITE_MAX - joueursPresents.size(); }
    public boolean estPlein() { return joueursPresents.size() >= CAPACITE_MAX; }

    public synchronized void rejoindre(String joueurId) {
        if (joueurId == null || joueurId.isBlank()) {
            throw new IllegalArgumentException("Identifiant de joueur invalide");
        }
        if (etat == EtatLobby.PARTIE_DEMARREE) {
            throw new PartieDejaDemarreeException();
        }
        if (joueursPresents.contains(joueurId)) {
            throw new DejaMembreException();
        }
        if (estPlein()) {
            throw new LobbyPleinException();
        }
        joueursPresents.add(joueurId);
        if (hostId == null) {
            hostId = joueurId;
        }
    }

    public synchronized void selectionnerHeros(String joueurId, HerosMock heros) {
        if (etat != EtatLobby.OUVERT) {
            throw new PartieDejaDemarreeException();
        }
        if (!joueursPresents.contains(joueurId)) {
            throw new JoueurPasMembreException();
        }
        if (heros == null) {
            throw new IllegalArgumentException("Héros invalide");
        }
        selectionsParJoueur.put(joueurId, heros);
    }

    public boolean tousOntSelectionne() {
        return !joueursPresents.isEmpty() && selectionsParJoueur.size() == joueursPresents.size();
    }

    public List<HerosMock> getHerosSelectionnesEnOrdre() {
        List<HerosMock> resultat = new ArrayList<>();
        for (String joueurId : joueursPresents) {
            resultat.add(selectionsParJoueur.get(joueurId));
        }
        return resultat;
    }

    public synchronized void demarrerPartie() {
        if (etat != EtatLobby.OUVERT) {
            throw new PartieDejaDemarreeException();
        }
        etat = EtatLobby.PARTIE_DEMARREE;
    }
}
