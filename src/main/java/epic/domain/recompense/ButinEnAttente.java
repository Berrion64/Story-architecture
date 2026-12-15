package epic.domain.recompense;

import epic.domain.erreur.Exiger;
import epic.domain.heros.Objet;

public record ButinEnAttente(String id, Objet objet) {

    public ButinEnAttente {
        Exiger.texte(id, "id");
        Exiger.present(objet, "objet");
    }

    public String nomObjet() {
        return objet.nom();
    }
}
