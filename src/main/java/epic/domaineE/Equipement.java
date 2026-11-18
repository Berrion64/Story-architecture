package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.TypeObjet;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.Optional;

public final class Equipement {
    private Equipement() {}

    private static void verifierClasse(Heros h, Objet o) {
        if (o.classes() != null && !o.classes().isEmpty() && !o.classes().contains(h.getClasse())) {
            throw new ErreurJeu(CodeErreur.RESTRICTION_CLASSE,
                    h.getClasse() + " ne peut pas utiliser « " + o.nom() + " »", 403);
        }
    }

    /**
     * Équipe / change d'arme. En combat, le changement d'arme est une action principale :
     * c'est executerActionPrincipale (C) qui appelle cette méthode.
     */
    public static Objet equiperArme(Heros h, String objetId) {
        Objet o = Inventaire.trouverObjet(h, objetId);
        if (o.type() != TypeObjet.ARME)
            throw new ErreurJeu(CodeErreur.TYPE_OBJET_INVALIDE, "« " + o.nom() + " » n'est pas une arme");
        verifierClasse(h, o);
        h.setArmeEquipeeId(o.id());
        return o;
    }

    public static Objet equiperArmure(Heros h, String objetId) {
        Objet o = Inventaire.trouverObjet(h, objetId);
        if (o.type() != TypeObjet.ARMURE)
            throw new ErreurJeu(CodeErreur.TYPE_OBJET_INVALIDE, "« " + o.nom() + " » n'est pas une armure");
        verifierClasse(h, o);
        h.setArmureEquipeeId(o.id());
        return o;
    }

    /** Équipe selon le type de l'objet (arme ou armure). */
    public static Objet equiper(Heros h, String objetId) {
        Objet o = Inventaire.trouverObjet(h, objetId);
        return o.type() == TypeObjet.ARMURE ? equiperArmure(h, objetId) : equiperArme(h, objetId);
    }

    public static Optional<Objet> getArmeEquipee(Heros h) { return trouver(h, h.getArmeEquipeeId()); }
    public static Optional<Objet> getArmureEquipee(Heros h) { return trouver(h, h.getArmureEquipeeId()); }

    private static Optional<Objet> trouver(Heros h, String id) {
        if (id == null) return Optional.empty();
        return h.getInventaire().stream().filter(o -> o.id().equals(id)).findFirst();
    }

    /** Pour C (combat) : CA de base fournie par l'armure (10 sans armure). */
    public static int getCABase(Heros h) {
        return getArmureEquipee(h).map(Objet::ca).orElse(10);
    }
}
