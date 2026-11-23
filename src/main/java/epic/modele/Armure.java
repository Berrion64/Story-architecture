package epic.modele;

import java.util.Set;

public record Armure(String id, String cle, String nom, int caBase, boolean ajouteModDexterite,
                     Set<CategorieEquipement> categories) implements Equipable {
    public static final int CA_SANS_ARMURE = 10;

    public Armure {
        categories = Set.copyOf(categories);
    }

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
