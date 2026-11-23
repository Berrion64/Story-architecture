package epic.inventaire;

import epic.modele.Objet;
import epic.modele.TypeObjet;

public record ObjetVue(String id, String cle, String nom, TypeObjet type, String description) {
    public static ObjetVue de(Objet objet) {
        return new ObjetVue(objet.id(), objet.cle(), objet.nom(), objet.type(), objet.description());
    }
}
