package epic.infrastructure;

import java.time.Clock;

public record Stockage(DepotsMemoire depots, JournalMemoire journal, CatalogueMemoire catalogue,
                       RegistreRecompensesMemoire registre) {

    public static Stockage enMemoire(Clock horloge) {
        return new Stockage(new DepotsMemoire(), new JournalMemoire(horloge), CatalogueMemoire.parDefaut(),
                new RegistreRecompensesMemoire());
    }
}
