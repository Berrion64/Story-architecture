package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Inventaire;

import java.util.List;

public record InventaireOutput(List<ObjetOutput> objets, int taille, int capaciteMax,
                               String armeEquipeeId, String armureEquipeeId) {

    public static InventaireOutput de(Hero hero) {
        return new InventaireOutput(
                hero.objets().stream()
                        .map(ObjetOutput::de)
                        .toList(),
                hero.nombreObjets(),
                Inventaire.CAPACITE_MAX,
                hero.armeEquipee()
                        .map(Arme::id)
                        .orElse(null),
                hero.armureEquipee()
                        .map(Armure::id)
                        .orElse(null)
        );
    }
}
