package epic.application.inventaire;

import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.Potions;
import epic.domain.partie.Partie;

import java.util.Optional;

public class UtiliserPotion {
    private final DepotHeros herosDepot;
    private final ActionsHorsCombat horsCombat;
    private final Potions potions;

    public UtiliserPotion(DepotHeros herosDepot, ActionsHorsCombat horsCombat, Potions potions) {
        this.herosDepot = herosDepot;
        this.horsCombat = horsCombat;
        this.potions = potions;
    }

    public PotionOutput executer(CommandeObjet commande) {
        Heros heros = herosDepot.obtenirHeros(commande.herosId());
        Optional<Partie> partie = horsCombat.exigerHorsCombat(heros, "utiliser une potion");
        Potions.ResultatPotion resultat = potions.utiliserPotionSoin(heros, commande.objetId());
        horsCombat.journaliser(partie, heros.getNom() + " boit une potion de soin et récupère "
                + resultat.pvRendus() + " PV");
        return new PotionOutput(resultat.jet(), resultat.pvRendus(), resultat.pvActuels());
    }
}
