package epic.inventaire;

import epic.journal.Journal;
import epic.modele.Equipable;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.Optional;

/**
 * Cas d'utilisation de l'inventaire exposés par l'API : consulter, équiper, utiliser une potion, jeter.
 * <p>
 * Principe du §18 du PDF : le client ne peut pas contourner une action du domaine. En combat, changer d'arme
 * et utiliser une potion consomment l'action principale; ces actions passent donc par le combat (C), et
 * les versions « hors combat » d'ici sont refusées tant qu'un combat est actif.
 */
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
        return InventaireVue.de(herosDepot.obtenirHeros(herosId).getInventaire());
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
        Objet objet = heros.getInventaire().retirer(objetId);
        journaliser(partie, heros.getNom() + " jette " + objet.nom());
        return ObjetVue.de(objet);
    }

    /** La partie du héros (vide s'il n'est dans aucune partie); refuse l'action si cette partie est en combat. */
    private Optional<Partie> partieHorsCombat(Heros heros, String action) {
        Optional<Partie> partie = parties.trouverPartieDuHeros(heros.getId());
        if (partie.filter(Partie::estEnCombat).isPresent()) {
            throw new ErreurJeu(CodeErreur.ACTION_INTERDITE_EN_COMBAT,
                    "Impossible de " + action + " pendant un combat : utilisez les actions de combat");
        }
        return partie;
    }

    private void journaliser(Optional<Partie> partie, String message) {
        partie.ifPresent(p -> journal.logEvenement(p.getId(), message));
    }
}
