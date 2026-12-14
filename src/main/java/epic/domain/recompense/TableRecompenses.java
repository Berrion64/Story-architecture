package epic.domain.recompense;

import combat.domain.GestionRencontres;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TableRecompenses {
    public record Recompense(String nom, List<String> butin) {
        public Recompense {
            butin = List.copyOf(butin);
        }
    }

    private final Map<String, Recompense> parRencontre;

    public TableRecompenses(Map<String, Recompense> parRencontre) {
        this.parRencontre = Map.copyOf(parRencontre);
    }

    public static TableRecompenses parDefaut() {
        return new TableRecompenses(Map.of(
                GestionRencontres.PATROUILLE_GOBELINE,
                new Recompense("Patrouille gobeline", List.of("potion_soin", "dague")),
                GestionRencontres.CAMPEMENT_ORC,
                new Recompense("Campement orc", List.of("hache")),
                GestionRencontres.ANTRE_DU_TROLL,
                new Recompense("Antre du troll", List.of("armure_cuir"))));
    }

    public Optional<Recompense> pour(String rencontreId) {
        return Optional.ofNullable(parRencontre.get(rencontreId));
    }
}
