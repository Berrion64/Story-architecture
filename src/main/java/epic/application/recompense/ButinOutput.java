package epic.application.recompense;

import epic.application.inventaire.ObjetOutput;
import epic.domain.recompense.ButinEnAttente;

public record ButinOutput(String id, ObjetOutput objet) {

    public static ButinOutput de(ButinEnAttente butin) {
        return new ButinOutput(butin.id(), ObjetOutput.de(butin.objet()));
    }
}
