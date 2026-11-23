package epic.modele;

import java.util.Set;

public record Arme(String id, String cle, String nom, De degats, Caracteristique caracteristique,
                   Set<CategorieEquipement> categories) implements Equipable {
    public Arme {
        categories = Set.copyOf(categories);
    }

    @Override public TypeObjet type() { return TypeObjet.ARME; }

    @Override public String description() {
        return "Dégâts " + degats.notation() + " (" + caracteristique.getNom() + ")";
    }

    @Override public void equiperSur(Inventaire inventaire) { inventaire.equiperArme(this); }
}
