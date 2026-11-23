package epic.inventaire;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Heros;
import epic.modele.Inventaire;

import java.util.List;

public record InventaireVue(List<ObjetVue> objets, int taille, int capaciteMax,
                            String armeEquipeeId, String armureEquipeeId) {
    public static InventaireVue de(Heros heros) {
        return new InventaireVue(
                heros.objets().stream().map(ObjetVue::de).toList(),
                heros.nombreObjets(),
                Inventaire.CAPACITE_MAX,
                heros.armeEquipee().map(Arme::id).orElse(null),
                heros.armureEquipee().map(Armure::id).orElse(null));
    }
}
