package combat.domain;

import java.util.List;

public class Combat {
    private List<Participant> participants;
    private EtatCombat etat;

    public Combat(List<Participant> participants) {
        this.participants = participants;
        this.etat = EtatCombat.EN_COURS;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public EtatCombat getEtat() {
        return etat;
    }
}

