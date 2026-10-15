package combat.domain;

import java.util.List;
import java.util.ArrayList;


public class Combat {

    private final List<Participant> participants;
    private List<Participant> ordreInitiative;

    private int roundActuel;
    private int indexTourActif;
    private EtatCombat etat;
    private EquipeCombat equipeGagnante;
    private boolean actionPrincipaleUtilisee = false;
    private Participant participantEnDefense;


    public Combat(List<Participant> participants) {

        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Le combat doit avoir des participants.");
        }

        for (Participant participant : participants) {
            if (participant == null) {
                throw new IllegalArgumentException("Un participant ne peut pas être null.");
            }

            if (participant.getId() == null || participant.getId().isBlank()) {
                throw new IllegalArgumentException("Chaque participant doit avoir un identifiant.");
            }

            if (participant.getEquipe() == null) {
                throw new IllegalArgumentException("Chaque participant doit appartenir à une équipe.");
            }
        }

        this.participants = new ArrayList<>(participants);
        this.ordreInitiative = new ArrayList<>();

        this.roundActuel = 1;
        this.indexTourActif = 0;
        this.etat = EtatCombat.EN_COURS;
    }


    public List<Participant> getParticipants() {
        return List.copyOf(participants);
    }

    public List<Participant> getOrdreInitiative() {
        return List.copyOf(ordreInitiative);
    }

    public int getRoundActuel() {
        return roundActuel;
    }

    public int getIndexTourActif() {
        return indexTourActif;
    }

    public EtatCombat getEtat() {
        return etat;
    }

    public void initialiserOrdreInitiative(CalculateurInitiative calculateur) {

        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat n'est pas en cours.");
        }

        if (participants.isEmpty()) {
            throw new IllegalStateException("Le combat doit avoir des participants.");
        }

        if (!ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'initiative a déjà été calculée.");
        }

        ordreInitiative = new ArrayList<>(calculateur.calculerOrdre(participants));

        indexTourActif = 0;
    }

    public void verifierFinCombat() {
        boolean herosVivants = false;
        boolean creaturesVivantes = false;

        for (Participant p : participants) {
            if (!p.estCapableDeCombattre()) {
                continue;
            }

            if (p.getEquipe() == EquipeCombat.HEROS) {
                herosVivants = true;
            } else if (p.getEquipe() == EquipeCombat.CREATURES) {
                creaturesVivantes = true;
            }
        }

        if (!herosVivants && !creaturesVivantes) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = null;
        } else if (!herosVivants) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = EquipeCombat.CREATURES;
        } else if (!creaturesVivantes) {
            etat = EtatCombat.TERMINE;
            equipeGagnante = EquipeCombat.HEROS;
        }
    }

    public EquipeCombat getEquipeGagnante() {

        return equipeGagnante;
    }


    public Participant getParticipantActif() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        return ordreInitiative.get(indexTourActif);
    }


    public void passerAuTourSuivant() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }


        verifierFinCombat();

        if (etat != EtatCombat.EN_COURS) {
            return;
        }

        int nombreParticipants = ordreInitiative.size();


        for (int i = 0; i < nombreParticipants; i++) {
            indexTourActif++;

            if (indexTourActif >= nombreParticipants) {
                indexTourActif = 0;
                roundActuel++;
            }

            Participant candidat = ordreInitiative.get(indexTourActif);

            if (candidat.estCapableDeCombattre()) {
                actionPrincipaleUtilisee = false;
                return;
            }
        }

        verifierFinCombat();

        if (etat == EtatCombat.EN_COURS) {
            etat = EtatCombat.TERMINE;
        }
    }


    public ResultatAttaque executerAttaque(Participant cible, SystemeAttaque systeme, int bonusAttaque, int nbDesDegats, int facesDegats, int bonusDegats) {

        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }

        if (cible == null || systeme == null) {
            throw new IllegalArgumentException("La cible et le système d'attaque sont obligatoires.");
        }

        Participant attaquant = getParticipantActif();


        Participant cibleDuCombat = null;

        for (Participant participant : participants) {
            if (participant.getId().equals(cible.getId())) {
                cibleDuCombat = participant;
                break;
            }
        }

        if (cibleDuCombat == null) {
            throw new IllegalArgumentException("La cible ne participe pas à ce combat.");
        }


        ResultatAttaque resultat = systeme.attaquer(attaquant, cibleDuCombat, bonusAttaque, nbDesDegats, facesDegats, bonusDegats);


        actionPrincipaleUtilisee = true;


        verifierFinCombat();

        return resultat;
    }

    public void defendre() {
        if (etat != EtatCombat.EN_COURS) {
            throw new IllegalStateException("Le combat est terminé.");
        }

        if (ordreInitiative.isEmpty()) {
            throw new IllegalStateException("L'ordre d'initiative n'a pas été initialisé.");
        }

        if (actionPrincipaleUtilisee) {
            throw new IllegalStateException("L'action principale a déjà été utilisée ce tour-ci.");
        }

        Participant actif = getParticipantActif();

        if (!actif.estCapableDeCombattre()) {
            throw new IllegalStateException("Ce participant ne peut plus combattre.");
        }

        participantEnDefense = actif;
        actionPrincipaleUtilisee = true;
    }

    public int getClasseArmureEffective(Participant participant) {
        if (participant == null) {
            throw new IllegalArgumentException("Participant obligatoire.");
        }

        int bonusDefense = participant.equals(participantEnDefense) ? 2 : 0;

        return participant.getClasseArmure() + bonusDefense;
    }


}