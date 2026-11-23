package epic.inventaire;

import epic.journal.Journal;
import epic.modele.Equipable;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.shared.ActionInterditeEnCombatException;

import java.util.Optional;

public class ServiceInventaire {
    private final DepotHeros herosDepot;
    private final DepotParties parties;
    private final Equipement equipement;
    private final Potions potions;
    private final Journal journal;

    public ServiceInventaire(DepotHeros herosDepot, DepotParties parties, Equipement equipement,
                             Potions potions, Journal journal) {
        this.herosDepot = herosDepot;
        this.parties = parties;
        this.equipement = equipement;
        this.potions = potions;
        this.journal = journal;
    }

    public InventaireVue consulter(String herosId) {
        return InventaireVue.de(herosDepot.obtenirHeros(herosId));
    }

    public ObjetVue equiper(String herosId, String objetId) {
        Heros heros = herosDepot.obtenirHeros(herosId);
        Optional<Partie> partie = partieHorsCombat(heros, "changer d'équipement");
        Equipable equipable = equipement.equiper(heros, objetId);
        journaliser(partie, heros.getNom() + " équipe " + equipable.nom());
        return ObjetVue.de(equipable);
    }

    public Potions.ResultatPotion utiliserPotion(String herosId, String objetId) {
        Heros heros = herosDepot.obtenirHeros(herosId);
        Optional<Partie> partie = partieHorsCombat(heros, "utiliser une potion");
        Potions.ResultatPotion resultat = potions.utiliserPotionSoin(heros, objetId);
        journaliser(partie, heros.getNom() + " boit une potion de soin et récupère " + resultat.pvRendus() + " PV");
        return resultat;
    }

    public ObjetVue jeter(String herosId, String objetId) {
        Heros heros = herosDepot.obtenirHeros(herosId);
        Optional<Partie> partie = partieHorsCombat(heros, "jeter un objet");
        Objet objet = heros.retirerObjet(objetId);
        journaliser(partie, heros.getNom() + " jette " + objet.nom());
        return ObjetVue.de(objet);
    }

    private Optional<Partie> partieHorsCombat(Heros heros, String action) {
        Optional<Partie> partie = parties.trouverPartieDuHeros(heros.getId());
        if (partie.filter(Partie::estEnCombat).isPresent()) {
            throw new ActionInterditeEnCombatException(action);
        }
        return partie;
    }

    private void journaliser(Optional<Partie> partie, String message) {
        partie.ifPresent(enCours -> journal.logEvenement(enCours.getId(), message));
    }
}
