package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.TypeObjet;
import epic.shared.CodeErreur;
import epic.shared.Des;
import epic.shared.ErreurJeu;

public final class Potions {
    public record ResultatPotion(int jet, int soigne, int pvActuels) {}

    private Potions() {}

    /** Potion de soin : 2d4+2, plafonnée aux PV max, disparaît après usage. */
    public static ResultatPotion utiliserPotionSoin(Heros h, String objetId) {
        Objet o = Inventaire.trouverObjet(h, objetId);
        if (o.type() != TypeObjet.POTION)
            throw new ErreurJeu(CodeErreur.TYPE_OBJET_INVALIDE, "« " + o.nom() + " » n'est pas une potion");
        var s = o.soin();
        Des.ResultatDe jet = Des.roll(s.nb(), s.faces(), s.bonus());
        int avant = h.getPvActuels();
        h.setPvActuels(Math.min(h.getPvMax(), avant + jet.total()));
        Inventaire.retirerObjet(h, o.id());
        return new ResultatPotion(jet.total(), h.getPvActuels() - avant, h.getPvActuels());
    }
}
