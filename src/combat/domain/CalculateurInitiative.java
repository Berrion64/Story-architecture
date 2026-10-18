package combat.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalculateurInitiative {

    private final combat.domain.des.LanceurDeDes lanceurDeDes;

    public CalculateurInitiative(combat.domain.des.LanceurDeDes lanceurDeDes) {

        if (lanceurDeDes == null) {
            throw new IllegalArgumentException("Le lanceur de dés est obligatoire.");
        }

        this.lanceurDeDes = lanceurDeDes;
    }

    public List<Participant> calculerOrdre(List<Participant> participants) {
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("La liste des participants ne peut pas être vide.");
        }

        for (Participant participant : participants) {
            if (participant == null) {
                throw new IllegalArgumentException("Un participant ne peut pas être null.");
            }
        }

        Map<String, Integer> scores = new HashMap<>();

        for (Participant participant : participants) {
            int score = lanceurDeDes.roll(1, 20, participant.getBonusInitiative());

            scores.put(participant.getId(), score);
        }

        List<Participant> ordre = new ArrayList<>(participants);

        ordre.sort(Comparator.comparingInt((Participant p) -> scores.get(p.getId())).reversed());

        return List.copyOf(ordre);
    }
}
