package epic.domain.heros;

import java.util.List;
import java.util.Map;
import epic.domain.hero.entity.Hero;
import static epic.domain.heros.ClasseHeros.CLERC;
import static epic.domain.heros.ClasseHeros.GUERRIER;
import static epic.domain.heros.ClasseHeros.MAGE;
import static epic.domain.heros.ClasseHeros.RODEUR;

public class EquipementInitial {
    private static final Map<ClasseHeros, List<String>> KITS = Map.of(
            GUERRIER, List.of("epee_longue", "armure_mailles"),
            RODEUR, List.of("arc", "armure_cuir"),
            MAGE, List.of("baton"),
            CLERC, List.of("masse", "armure_mailles"));

    private final CatalogueObjets catalogue;
    private final Equipement equipement;

    public EquipementInitial(CatalogueObjets catalogue, Equipement equipement) {
        this.catalogue = catalogue;
        this.equipement = equipement;
    }

    public void attribuer(Heros heros) {
        for (String cle : KITS.getOrDefault(heros.getClasse(), List.of())) {
            Objet objet = catalogue.creer(cle);
            heros.ajouterObjet(objet);
            equipement.equiper(heros, objet.id());
        }
    }

    public void attribuer(Hero hero) {
        ClasseHeros classe = switch (hero.getHeroClass()) {
            case WARRIOR -> GUERRIER;
            case RANGER -> RODEUR;
            case MAGE -> MAGE;
            case CLERIC -> CLERC;
        };

        for (String cle : KITS.getOrDefault(classe, List.of())) {
            Objet objet = catalogue.creer(cle);
            hero.ajouterObjet(objet);

            if (objet instanceof Equipable equipable) {
                hero.equiper(equipable);
            }
        }
    }

}
