package epic.domain.heros;

import java.util.Map;
import java.util.stream.Collectors;

public final class IdentifiantsCatalogue {

    private static final Map<String, String> CLES = Map.of(
            "longsword", "epee_longue",
            "axe", "hache",
            "mace", "masse",
            "dagger", "dague",
            "bow", "arc",
            "staff", "baton",
            "leather-armor", "armure_cuir",
            "chain-mail", "armure_mailles",
            "healing-potion", "potion_soin"
    );

    private static final Map<String, String> IDENTIFIANTS = CLES.entrySet().stream()
            .collect(Collectors.toUnmodifiableMap(Map.Entry::getValue, Map.Entry::getKey));

    private IdentifiantsCatalogue() {
    }

    public static String cleDe(String equipmentId) {
        String cle = CLES.get(equipmentId);
        if (cle == null) {
            throw new ObjetInconnuDuCatalogueException(equipmentId);
        }
        return cle;
    }

    public static String equipmentIdDe(String cle) {
        return IDENTIFIANTS.getOrDefault(cle, cle);
    }
}
