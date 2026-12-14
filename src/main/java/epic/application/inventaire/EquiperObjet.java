package epic.application.inventaire;

import epic.domain.heros.DepotHeros;
import epic.domain.heros.Equipable;
import epic.domain.heros.Equipement;
import epic.domain.heros.Heros;
import epic.domain.partie.Partie;

import java.util.Optional;

public class EquiperObjet {
    private final DepotHeros herosDepot;
    private final ActionsHorsCombat horsCombat;
    private final Equipement equipement;

    public EquiperObjet(DepotHeros herosDepot, ActionsHorsCombat horsCombat, Equipement equipement) {
        this.herosDepot = herosDepot;
        this.horsCombat = horsCombat;
        this.equipement = equipement;
    }

    public ObjetOutput executer(CommandeObjet commande) {
        Heros heros = herosDepot.obtenirHeros(commande.herosId());
        Optional<Partie> partie = horsCombat.exigerHorsCombat(heros, "changer d'équipement");
        Equipable equipable = equipement.equiper(heros, commande.objetId());
        horsCombat.journaliser(partie, heros.getNom() + " équipe " + equipable.nom());
        return ObjetOutput.de(equipable);
    }
}
