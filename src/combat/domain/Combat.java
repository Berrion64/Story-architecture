package combat.domain;

import java.util.List;
import java.util.ArrayList;

public class Combat {

    private final List<Participant> participants;
    private List<Participant> ordreInitiative;

    private int roundActuel;
    private int indexTourActif;
    private EtatCombat etat;

    public Combat(List<Participant> participants) {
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

}