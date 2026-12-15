package epic.application.inventaire;

import epic.domain.heros.Objet;

public record ObjetOutput(String id, String cle, String nom, String type, String description) {

    public static ObjetOutput de(Objet objet) {
        return new ObjetOutput(objet.id(), objet.cle(), objet.nom(), objet.type().name(), objet.description());
    }
}
