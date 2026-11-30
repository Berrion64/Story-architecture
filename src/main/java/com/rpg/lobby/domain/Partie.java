package com.rpg.lobby.domain;

import com.rpg.lobby.domain.exception.ActionImpossibleException;

import java.util.ArrayList;
import java.util.List;

public class Partie {
    private final String id;
    private final List<HerosMock> groupe;
    private final List<String> rencontresRemportees;
    private EtatPartie etat;
    private String combatActifId;

    public Partie(String id, Lobby lobby) {
        if (id == null || id.isBlank()) {
            throw new ActionImpossibleException("Identifiant de partie invalide.");
        }
        if (lobby == null) {
            throw new ActionImpossibleException("Impossible de lancer une partie sans lobby.");
        }
        if (!lobby.tousOntSelectionne()) {
            throw new ActionImpossibleException("Tous les joueurs du lobby doivent avoir sélectionné un héros avant de lancer la partie.");
        }
        lobby.demarrerPartie();
        this.id = id;
        this.groupe = new ArrayList<>(lobby.getHerosSelectionnesEnOrdre());
        this.rencontresRemportees = new ArrayList<>();
        this.etat = EtatPartie.EN_COURS;
        this.combatActifId = null;
    }

    public String getId() {
        return id;
    }

    public List<HerosMock> getGroupe() {
        return List.copyOf(groupe);
    }

    public List<String> getRencontresRemportees() {
        return List.copyOf(rencontresRemportees);
    }

    public EtatPartie getEtat() {
        return etat;
    }

    public boolean estTerminee() {
        return etat == EtatPartie.TERMINEE;
    }

    public boolean aUnCombatActif() {
        return combatActifId != null;
    }

    public void demarrerCombat(String combatId) {
        verifierPartieEnCours();
        if (aUnCombatActif()) {
            throw new ActionImpossibleException("Un combat est déjà en cours pour cette partie.");
        }
        if (combatId == null || combatId.isBlank()) {
            throw new ActionImpossibleException("Identifiant de combat invalide.");
        }
        combatActifId = combatId;
    }

    public void terminerCombat(String nomRencontre, boolean victoireDuGroupe) {
        if (!aUnCombatActif()) {
            throw new ActionImpossibleException("Aucun combat actif à terminer.");
        }
        combatActifId = null;
        if (victoireDuGroupe && nomRencontre != null && !rencontresRemportees.contains(nomRencontre)) {
            rencontresRemportees.add(nomRencontre);
        }
        verifierFinDePartie();
    }

    public void verifierFinDePartie() {
        boolean tousHorsCombat = groupe.stream().allMatch(HerosMock::estHorsCombat);
        if (tousHorsCombat && etat == EtatPartie.EN_COURS) {
            etat = EtatPartie.TERMINEE;
        }
    }

    private void verifierPartieEnCours() {
        if (estTerminee()) {
            throw new ActionImpossibleException("Cette partie est terminée.");
        }
    }
}
