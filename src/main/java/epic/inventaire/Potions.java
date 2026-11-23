package epic.inventaire;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.PotionSoin;
import epic.shared.CodeErreur;
import epic.shared.Des;
import epic.shared.ErreurJeu;

/**
 * Potion de soin (§7 du PDF) : soin de 2d4 + 2 PV, jamais au-delà des PV maximum, la potion disparaît.
 * En combat, utiliser une potion consomme l'action principale : c'est C qui en décide avant d'appeler ici.
 */
public class Potions {

    /** @param jet soin tiré; @param pvRendus PV réellement récupérés (après plafonnement). */
    public record ResultatPotion(int jet, int pvRendus, int pvActuels) {}

    private final Des des;

    public Potions(Des des) {
        this.des = des;
    }

    public ResultatPotion utiliserPotionSoin(Heros heros, String objetId) {
        PotionSoin potion = trouverPotion(heros, objetId);
        verifierPeutAgir(heros);
        int jet = potion.soin().lancer(des).total();
        int pvAvant = heros.getPvActuels();
        heros.setPvActuels(Math.min(heros.getPvMax(), pvAvant + jet));
        heros.getInventaire().retirer(potion.id());
        return new ResultatPotion(jet, heros.getPvActuels() - pvAvant, heros.getPvActuels());
    }

    private PotionSoin trouverPotion(Heros heros, String objetId) {
        Objet objet = heros.getInventaire().trouver(objetId);
        if (!(objet instanceof PotionSoin potion)) {
            throw new ErreurJeu(CodeErreur.TYPE_OBJET_INVALIDE, "« " + objet.nom() + " » n'est pas une potion de soin");
        }
        return potion;
    }

    /** À 0 PV, le héros est hors combat et ne peut plus effectuer d'action (§6 du PDF). */
    private void verifierPeutAgir(Heros heros) {
        if (heros.getPvActuels() <= 0) {
            throw new ErreurJeu(CodeErreur.HEROS_HORS_COMBAT,
                    heros.getNom() + " est hors combat et ne peut pas utiliser de potion");
        }
    }
}
