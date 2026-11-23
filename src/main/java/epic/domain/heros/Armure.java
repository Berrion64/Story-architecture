package epic.domain.heros;

import epic.domain.erreur.Exiger;

import java.util.Set;

public record Armure(String id, String cle, String nom, int caBase, boolean ajouteModDexterite,
                     Set<CategorieEquipement> categories) implements Equipable {
    public static final int CA_SANS_ARMURE = 10;

    public Armure {
        Exiger.texte(id, "id");
        Exiger.texte(cle, "cle");
        Exiger.texte(nom, "nom");
        if (caBase <= 0) {
            throw new ClasseArmureInvalideException(caBase);
        }
        categories = Set.copyOf(Exiger.present(categories, "categories"));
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
