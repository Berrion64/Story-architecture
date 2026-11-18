package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;

public final class Inventaire {
    public record Vue(List<Objet> objets, int taille, int max, String armeEquipeeId, String armureEquipeeId) {}

    private Inventaire() {}

    public static Objet trouverObjet(Heros h, String objetId) {
        return h.getInventaire().stream().filter(o -> o.id().equals(objetId)).findFirst()
                .orElseThrow(() -> new ErreurJeu(CodeErreur.OBJET_INTROUVABLE,
                        "Objet " + objetId + " absent de l'inventaire", 404));
    }

    /** Ajoute un objet ; refuse si l'inventaire est plein (max 10). */
    public static Objet ajouterObjet(Heros h, Objet objet) {
        if (objet == null) throw new ErreurJeu(CodeErreur.OBJET_INTROUVABLE, "Objet inconnu du catalogue", 404);
        if (h.getInventaire().size() >= Catalogue.MAX_INVENTAIRE) {
            throw new ErreurJeu(CodeErreur.INVENTAIRE_PLEIN,
                    "Inventaire plein (max " + Catalogue.MAX_INVENTAIRE + ")", 409);
        }
        h.getInventaire().add(objet);
        return objet;
    }

    public static Objet ajouterObjetParCle(Heros h, String cle) {
        Objet o = Catalogue.creerObjet(cle);
        if (o == null) throw new ErreurJeu(CodeErreur.OBJET_INTROUVABLE, "Objet \"" + cle + "\" inconnu du catalogue", 404);
        return ajouterObjet(h, o);
    }

    /** Retire un objet ; le déséquipe automatiquement s'il était équipé. */
    public static Objet retirerObjet(Heros h, String objetId) {
        Objet o = trouverObjet(h, objetId);
        h.getInventaire().removeIf(x -> x.id().equals(objetId));
        if (objetId.equals(h.getArmeEquipeeId())) h.setArmeEquipeeId(null);
        if (objetId.equals(h.getArmureEquipeeId())) h.setArmureEquipeeId(null);
        return o;
    }

    public static Vue consulter(Heros h) {
        return new Vue(List.copyOf(h.getInventaire()), h.getInventaire().size(), Catalogue.MAX_INVENTAIRE,
                h.getArmeEquipeeId(), h.getArmureEquipeeId());
    }
}
