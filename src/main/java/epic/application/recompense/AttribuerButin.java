package epic.application.recompense;

import epic.application.inventaire.ObjetOutput;
import epic.domain.erreur.Exiger;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.recompense.ButinEnAttente;
import epic.domain.recompense.HerosHorsGroupeException;
import epic.domain.recompense.RegistreRecompenses;

public class AttribuerButin {
    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final RegistreRecompenses registre;
    private final Journal journal;

    public AttribuerButin(DepotParties parties, DepotHeros herosDepot, RegistreRecompenses registre, Journal journal) {
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.registre = registre;
        this.journal = journal;
    }

    public ObjetOutput executer(AttribuerButinCommande commande) {
        Exiger.texte(commande.herosId(), "herosId");
        Partie partie = parties.obtenirPartie(commande.partieId());
        Heros heros = herosDepot.obtenirHeros(commande.herosId());
        exigerMembreDuGroupe(partie, heros);
        ButinEnAttente butin = registre.attribuer(partie.getId(), commande.butinId(), heros::ajouterObjet);
        journal.logEvenement(partie.getId(), heros.getNom() + " reçoit " + butin.nomObjet());
        return ObjetOutput.de(butin.objet());
    }

    private static void exigerMembreDuGroupe(Partie partie, Heros heros) {
        if (!partie.contientHeros(heros.getId())) {
            throw new HerosHorsGroupeException(heros.getNom());
        }
    }
}
