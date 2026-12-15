package epic.api.inventaire;

import epic.application.inventaire.CommandeObjet;
import epic.application.inventaire.InventaireOutput;
import epic.application.inventaire.ObjetOutput;
import epic.application.inventaire.PotionOutput;

public final class InventaireMapper {
    private InventaireMapper() {}

    static CommandeObjet versCommande(String herosId, String objetId) {
        return new CommandeObjet(herosId, objetId);
    }

    public static InventaireResponse versReponse(InventaireOutput inventaire) {
        return new InventaireResponse(inventaire.objets().stream().map(InventaireMapper::versReponse).toList(),
                inventaire.taille(), inventaire.capaciteMax(), inventaire.armeEquipeeId(), inventaire.armureEquipeeId());
    }

    public static ObjetResponse versReponse(ObjetOutput objet) {
        return new ObjetResponse(objet.id(), objet.cle(), objet.nom(), objet.type(), objet.description());
    }

    static PotionResponse versReponse(PotionOutput potion) {
        return new PotionResponse(potion.jet(), potion.pvRendus(), potion.pvActuels());
    }
}
