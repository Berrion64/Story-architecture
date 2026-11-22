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
        interdireEnCombat(heros, "changer d'équipement");
        Equipable equipable = equipement.equiper(heros, objetId);
        journaliser(heros, heros.getNom() + " équipe " + equipable.nom());
        return ObjetVue.de(equipable);
    }

    public Potions.ResultatPotion utiliserPotion(String herosId, String objetId) {
        Heros heros = herosDepot.obtenirHeros(herosId);
        interdireEnCombat(heros, "utiliser une potion");
        Potions.ResultatPotion resultat = potions.utiliserPotionSoin(heros, objetId);
        journaliser(heros, heros.getNom() + " boit une potion de soin et récupère " + resultat.pvRendus() + " PV");
        return resultat;
    }

    public ObjetVue jeter(String herosId, String objetId) {
        Heros heros = herosDepot.obtenirHeros(herosId);
        interdireEnCombat(heros, "jeter un objet");
        Objet objet = heros.getInventaire().retirer(objetId);
        journaliser(heros, heros.getNom() + " jette " + objet.nom());
        return ObjetVue.de(objet);
    }

    private void interdireEnCombat(Heros heros, String action) {
        boolean enCombat = parties.trouverPartieDuHeros(heros.getId()).filter(Partie::estEnCombat).isPresent();
        if (enCombat) {
            throw new ErreurJeu(CodeErreur.ACTION_INTERDITE_EN_COMBAT,
                    "Impossible de " + action + " pendant un combat : utilisez les actions de combat");
        }
    }

    private void journaliser(Heros heros, String message) {
        parties.trouverPartieDuHeros(heros.getId()).ifPresent(partie -> journal.logEvenement(partie.getId(), message));
    }
}
