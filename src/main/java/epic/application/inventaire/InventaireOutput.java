package epic.application.inventaire;

import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Heros;
import epic.domain.heros.Inventaire;
import epic.domain.hero.entity.Hero;

import java.util.List;

public record InventaireOutput(List<ObjetOutput> objets, int taille, int capaciteMax,
                               String armeEquipeeId, String armureEquipeeId) {

    public static InventaireOutput de(Heros heros) {
        return new InventaireOutput(
                heros.objets().stream().map(ObjetOutput::de).toList(),
                heros.nombreObjets(),
                Inventaire.CAPACITE_MAX,
                heros.armeEquipee().map(Arme::id).orElse(null),
                heros.armureEquipee().map(Armure::id).orElse(null));
    }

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
