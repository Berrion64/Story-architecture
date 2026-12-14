package epic.domain.heros;

import epic.domain.erreur.Exiger;

import java.util.Set;

public record Arme(String id, String cle, String nom, De degats, Caracteristique caracteristique,
                   Set<CategorieEquipement> categories) implements Equipable {
    public Arme {
        Exiger.texte(id, "id");
        Exiger.texte(cle, "cle");
        Exiger.texte(nom, "nom");
        Exiger.present(degats, "degats");
        Exiger.present(caracteristique, "caracteristique");
        categories = Set.copyOf(Exiger.present(categories, "categories"));
    }

    @Override public TypeObjet type() { return TypeObjet.ARME; }

    @Override public String description() {
        return "Dégâts " + degats.notation() + " (" + caracteristique.getNom() + ")";
    }

    @Override public void equiperSur(Inventaire inventaire) { inventaire.equiperArme(this); }
}
