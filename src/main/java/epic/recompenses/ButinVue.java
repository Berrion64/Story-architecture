package epic.recompenses;

import epic.inventaire.ObjetVue;

public record ButinVue(String id, ObjetVue objet) {
    public static ButinVue de(ButinEnAttente butin) {
        return new ButinVue(butin.id(), ObjetVue.de(butin.objet()));
    }
}
