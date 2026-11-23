package epic.recompenses;

import epic.modele.Objet;
import epic.shared.Exiger;

public record ButinEnAttente(String id, Objet objet) {

    public ButinEnAttente {
        Exiger.texte(id, "id");
        Exiger.present(objet, "objet");
    }

    public String nomObjet() {
        return objet.nom();
    }
}
