package epic.recompenses;

import epic.inventaire.ObjetVue;

/** Représentation JSON d'un butin en attente d'attribution. */
public record ButinVue(String id, ObjetVue objet) {

    public static ButinVue de(ButinEnAttente butin) {
        return new ButinVue(butin.id(), ObjetVue.de(butin.objet()));
    }
}
