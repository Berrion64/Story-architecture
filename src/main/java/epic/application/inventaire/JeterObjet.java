package epic.application.inventaire;

import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.Objet;
import epic.domain.partie.Partie;

import java.util.Optional;

public class JeterObjet {
    private final DepotHeros herosDepot;
    private final ActionsHorsCombat horsCombat;

    public JeterObjet(DepotHeros herosDepot, ActionsHorsCombat horsCombat) {
        this.herosDepot = herosDepot;
        this.horsCombat = horsCombat;
    }

    public void executer(CommandeObjet commande) {
        Heros heros = herosDepot.obtenirHeros(commande.herosId());
        Optional<Partie> partie = horsCombat.exigerHorsCombat(heros, "jeter un objet");
        Objet objet = heros.retirerObjet(commande.objetId());
        horsCombat.journaliser(partie, heros.getNom() + " jette " + objet.nom());
    }
}
