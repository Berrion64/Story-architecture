package epic.infrastructure;

import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.Caracteristique;
import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.CategorieEquipement;
import epic.domain.heros.De;
import epic.domain.heros.Objet;
import epic.domain.heros.ObjetInconnuDuCatalogueException;
import epic.domain.heros.PotionSoin;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import static epic.domain.heros.Caracteristique.DEXTERITE;
import static epic.domain.heros.Caracteristique.FORCE;
import static epic.domain.heros.CategorieEquipement.ARC;
import static epic.domain.heros.CategorieEquipement.ARME_DE_MELEE;
import static epic.domain.heros.CategorieEquipement.ARMURE_LEGERE;
import static epic.domain.heros.CategorieEquipement.ARMURE_LOURDE;
import static epic.domain.heros.CategorieEquipement.BATON;
import static epic.domain.heros.CategorieEquipement.DAGUE;
import static epic.domain.heros.CategorieEquipement.EPEE;
import static epic.domain.heros.CategorieEquipement.HACHE;
import static epic.domain.heros.CategorieEquipement.MASSE;

public class CatalogueMemoire implements CatalogueObjets {
    private final Map<String, Function<String, Objet>> fabriques = new HashMap<>();

    public static CatalogueMemoire parDefaut() {
        CatalogueMemoire catalogue = new CatalogueMemoire();
        catalogue.enregistrerArme("epee_longue", "Épée longue", new De(1, 8, 0), FORCE, ARME_DE_MELEE, EPEE);
        catalogue.enregistrerArme("hache", "Hache", new De(1, 10, 0), FORCE, ARME_DE_MELEE, HACHE);
        catalogue.enregistrerArme("masse", "Masse", new De(1, 6, 0), FORCE, ARME_DE_MELEE, MASSE);
        catalogue.enregistrerArme("dague", "Dague", new De(1, 4, 0), DEXTERITE, ARME_DE_MELEE, DAGUE);
        catalogue.enregistrerArme("arc", "Arc", new De(1, 8, 0), DEXTERITE, ARC);
        catalogue.enregistrerArme("baton", "Bâton", new De(1, 6, 0), FORCE, ARME_DE_MELEE, BATON);
        catalogue.enregistrerArmure("armure_cuir", "Armure de cuir", 11, true, ARMURE_LEGERE);
        catalogue.enregistrerArmure("armure_mailles", "Armure de mailles", 16, false, ARMURE_LOURDE);
        catalogue.enregistrerPotionSoin("potion_soin", "Potion de soin", new De(2, 4, 2));
        // Identifiants anglais des stories H7-H9; les alias français restent compatibles avec les tests existants.
        catalogue.fabriques.put("longsword", catalogue.fabriques.get("epee_longue"));
        catalogue.fabriques.put("axe", catalogue.fabriques.get("hache"));
        catalogue.fabriques.put("mace", catalogue.fabriques.get("masse"));
        catalogue.fabriques.put("dagger", catalogue.fabriques.get("dague"));
        catalogue.fabriques.put("bow", catalogue.fabriques.get("arc"));
        catalogue.fabriques.put("staff", catalogue.fabriques.get("baton"));
        catalogue.fabriques.put("leather-armor", catalogue.fabriques.get("armure_cuir"));
        catalogue.fabriques.put("chain-mail", catalogue.fabriques.get("armure_mailles"));
        catalogue.fabriques.put("healing-potion", catalogue.fabriques.get("potion_soin"));
        return catalogue;
    }

    public void enregistrerArme(String cle, String nom, De degats, Caracteristique caracteristique,
                                CategorieEquipement... categories) {
        fabriques.put(cle, id -> new Arme(id, cle, nom, degats, caracteristique, Set.of(categories)));
    }

    public void enregistrerArmure(String cle, String nom, int caBase, boolean ajouteModDexterite,
                                  CategorieEquipement... categories) {
        fabriques.put(cle, id -> new Armure(id, cle, nom, caBase, ajouteModDexterite, Set.of(categories)));
    }

    public void enregistrerPotionSoin(String cle, String nom, De soin) {
        fabriques.put(cle, id -> new PotionSoin(id, cle, nom, soin));
    }

    @Override
    public Objet creer(String cle) {
        Function<String, Objet> fabrique = cle == null ? null : fabriques.get(cle);
        if (fabrique == null) {
            throw new ObjetInconnuDuCatalogueException(cle);
        }
        return fabrique.apply("obj-" + UUID.randomUUID());
    }
}
