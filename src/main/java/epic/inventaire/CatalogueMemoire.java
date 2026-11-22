package epic.inventaire;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Caracteristique;
import epic.modele.CategorieEquipement;
import epic.modele.De;
import epic.modele.Objet;
import epic.modele.PotionSoin;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import static epic.modele.Caracteristique.DEXTERITE;
import static epic.modele.Caracteristique.FORCE;
import static epic.modele.CategorieEquipement.ARC;
import static epic.modele.CategorieEquipement.ARME_DE_MELEE;
import static epic.modele.CategorieEquipement.ARMURE_LEGERE;
import static epic.modele.CategorieEquipement.ARMURE_LOURDE;
import static epic.modele.CategorieEquipement.BATON;
import static epic.modele.CategorieEquipement.DAGUE;
import static epic.modele.CategorieEquipement.EPEE;
import static epic.modele.CategorieEquipement.HACHE;
import static epic.modele.CategorieEquipement.MASSE;

/**
 * Catalogue en mémoire. Ajouter une arme, une armure ou une potion = UNE ligne dans {@link #parDefaut()}
 * (ou un appel à {@code enregistrer…}), sans modifier la logique d'inventaire ni d'équipement (§19 du PDF).
 */
public class CatalogueMemoire implements CatalogueObjets {
    private final Map<String, Function<String, Objet>> fabriques = new HashMap<>();

    /** Les objets de la première version (tableaux du §7 du PDF). */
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
            throw new ErreurJeu(CodeErreur.OBJET_INTROUVABLE, "Objet « " + cle + " » inconnu du catalogue");
        }
        return fabrique.apply("obj-" + UUID.randomUUID());
    }
}
