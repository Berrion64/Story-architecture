package combat.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalculateurInitiative {

    private final LanceurDeDes lanceurDeDes;

    public CalculateurInitiative(LanceurDeDes lanceurDeDes) {
        this.lanceurDeDes = lanceurDeDes;
    }

    public List<Participant> calculerOrdre(
            List<Participant> participants) {

        Map<String, Integer> scores = new HashMap<>();

        for (Participant participant : participants) {
            int score = lanceurDeDes.roll(
                    1,
                    20,
                    participant.getBonusInitiative()
            );

            scores.put(participant.getId(), score);
        }

        List<Participant> ordre = new ArrayList<>(participants);

        ordre.sort(
                Comparator.comparingInt(
                        (Participant p) -> scores.get(p.getId())
                ).reversed()
        );

        return List.copyOf(ordre);
    }
}
