package epic.inventaire;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Inventaire;

import java.util.List;

/** Représentation JSON de l'inventaire d'un héros : objets, capacité et équipement porté. */
public record InventaireVue(List<ObjetVue> objets, int taille, int capaciteMax,
                            String armeEquipeeId, String armureEquipeeId) {

    public static InventaireVue de(Inventaire inventaire) {
        return new InventaireVue(
                inventaire.objets().stream().map(ObjetVue::de).toList(),
                inventaire.taille(),
                Inventaire.CAPACITE_MAX,
                inventaire.armeEquipee().map(Arme::id).orElse(null),
                inventaire.armureEquipee().map(Armure::id).orElse(null));
    }
}
