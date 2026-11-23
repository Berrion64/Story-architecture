package epic.recompenses;

import epic.modele.Objet;

public record ButinEnAttente(String id, Objet objet) {

    public String nomObjet() {
        return objet.nom();
    }
}
