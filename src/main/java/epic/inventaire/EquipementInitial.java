package epic.inventaire;

import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Objet;

import java.util.List;
import java.util.Map;

import static epic.modele.ClasseHeros.CLERC;
import static epic.modele.ClasseHeros.GUERRIER;
import static epic.modele.ClasseHeros.MAGE;
import static epic.modele.ClasseHeros.RODEUR;

/**
 * Équipement initial de chaque classe (§5 du PDF) : placé dans l'inventaire ET équipé.
 * <b>À appeler par A à la création d'un héros</b> : {@code equipementInitial.attribuer(heros)}.
 */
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

    /** Pour un héros tout neuf (inventaire vide). */
    public void attribuer(Heros heros) {
        for (String cle : KITS.getOrDefault(heros.getClasse(), List.of())) {
            Objet objet = catalogue.creer(cle);
            heros.getInventaire().ajouter(objet);
            equipement.equiper(heros, objet.id());
        }
    }
}
