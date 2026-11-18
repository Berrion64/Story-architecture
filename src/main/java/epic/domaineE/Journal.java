package epic.domaineE;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** logEvenement(partieId, message) -> void  (contrat étape 0). À livrer EN PREMIER aux autres. */
public final class Journal {
    public record Evenement(int id, String horodatage, String message) {}

    private static final Map<String, List<Evenement>> JOURNAUX = new HashMap<>();
    private static Supplier<String> horloge = () -> Instant.now().toString();
    private static int seq = 0;

    private Journal() {}

    public static synchronized void logEvenement(String partieId, String message) {
        JOURNAUX.computeIfAbsent(partieId, k -> new ArrayList<>())
                .add(new Evenement(++seq, horloge.get(), String.valueOf(message)));
    }

    public static synchronized List<Evenement> getJournal(String partieId) {
        return List.copyOf(JOURNAUX.getOrDefault(partieId, List.of()));
    }

    /** Pour les tests. */
    public static synchronized void vider() { JOURNAUX.clear(); seq = 0; }
    public static synchronized void setHorloge(Supplier<String> h) { horloge = h; }
}
