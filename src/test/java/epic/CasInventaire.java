package epic;

import epic.application.inventaire.ActionsHorsCombat;
import epic.application.inventaire.CommandeObjet;
import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.EquiperObjet;
import epic.application.inventaire.InventaireOutput;
import epic.application.inventaire.JeterObjet;
import epic.application.inventaire.ObjetOutput;
import epic.application.inventaire.PotionOutput;
import epic.application.inventaire.UtiliserPotion;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Equipement;
import epic.domain.heros.Potions;

final class CasInventaire {
    private final ConsulterInventaire consulter;
    private final EquiperObjet equiper;
    private final UtiliserPotion utiliserPotion;
    private final JeterObjet jeter;

    CasInventaire(DepotHeros heros, ActionsHorsCombat horsCombat, Equipement equipement, Potions potions) {
        this.consulter = new ConsulterInventaire(heros);
        this.equiper = new EquiperObjet(heros, horsCombat, equipement);
        this.utiliserPotion = new UtiliserPotion(heros, horsCombat, potions);
        this.jeter = new JeterObjet(heros, horsCombat);
    }

    InventaireOutput consulter(String herosId) {
        return consulter.executer(herosId);
    }

    ObjetOutput equiper(String herosId, String objetId) {
        return equiper.executer(new CommandeObjet(herosId, objetId));
    }

    PotionOutput utiliserPotion(String herosId, String objetId) {
        return utiliserPotion.executer(new CommandeObjet(herosId, objetId));
    }

    void jeter(String herosId, String objetId) {
        jeter.executer(new CommandeObjet(herosId, objetId));
    }
}
