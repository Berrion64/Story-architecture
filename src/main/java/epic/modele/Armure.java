package epic.modele;

import java.util.Set;

/**
 * Armure (§7 du PDF) : fournit la classe d'armure (CA).
 * Armure de cuir = 11 + modificateur de Dextérité; armure de mailles = 16 sans bonus de Dextérité.
 */
public record Armure(String id, String cle, String nom, int caBase, boolean ajouteModDexterite,
                     Set<CategorieEquipement> categories) implements Equipable {

    /** CA d'un héros sans armure : 10 + modificateur de Dextérité. */
    public static final int CA_SANS_ARMURE = 10;

    public Armure {
        categories = Set.copyOf(categories);
    }

    /** CA procurée par cette armure pour un héros ayant ce modificateur de Dextérité. */
    public int calculerCA(int modificateurDexterite) {
        return ajouteModDexterite ? caBase + modificateurDexterite : caBase;
    }

    @Override public TypeObjet type() { return TypeObjet.ARMURE; }

    @Override public String description() {
        return ajouteModDexterite
                ? "CA " + caBase + " + modificateur de Dextérité"
                : "CA " + caBase + " (sans bonus de Dextérité)";
    }

    @Override public void equiperSur(Inventaire inventaire) { inventaire.equiperArmure(this); }
}
