package epic.recompenses;

import epic.inventaire.CatalogueObjets;
import epic.inventaire.ObjetVue;
import epic.journal.Journal;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.shared.ParametreRequisException;

import java.util.List;

public class ServiceButin {
    private final CatalogueObjets catalogue;
    private final RegistreRecompenses registre;
    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final Journal journal;

    public ServiceButin(CatalogueObjets catalogue, RegistreRecompenses registre, DepotParties parties,
                        DepotHeros herosDepot, Journal journal) {
        this.catalogue = catalogue;
        this.registre = registre;
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.journal = journal;
    }

    public List<ButinEnAttente> enregistrerRecompense(String partieId, Rencontre rencontre) {
        exigerNonRecuperee(partieId, rencontre);
        List<Objet> objets = rencontre.butin().stream().map(catalogue::creer).toList();
        return registre.enregistrerSiNouvelle(partieId, rencontre.id(), objets)
                .orElseThrow(() -> new RecompenseDejaRecupereeException(rencontre.nom()));
    }

    public List<ButinEnAttente> consulter(String partieId) {
        parties.obtenirPartie(partieId);
        return registre.butinEnAttente(partieId);
    }

    public ObjetVue attribuer(String partieId, String butinId, String herosId) {
        exigerHerosChoisi(herosId);
        Partie partie = parties.obtenirPartie(partieId);
        Heros heros = herosDepot.obtenirHeros(herosId);
        exigerMembreDuGroupe(partie, heros);
        ButinEnAttente butin = registre.attribuer(partieId, butinId, heros::ajouterObjet);
        journal.logEvenement(partieId, heros.getNom() + " reçoit " + butin.nomObjet());
        return ObjetVue.de(butin.objet());
    }

    private void exigerNonRecuperee(String partieId, Rencontre rencontre) {
        if (registre.estRecuperee(partieId, rencontre.id())) {
            throw new RecompenseDejaRecupereeException(rencontre.nom());
        }
    }

    private static void exigerHerosChoisi(String herosId) {
        if (herosId == null || herosId.isBlank()) {
            throw new ParametreRequisException("herosId");
        }
    }

    private static void exigerMembreDuGroupe(Partie partie, Heros heros) {
        if (!partie.contientHeros(heros.getId())) {
            throw new HerosHorsGroupeException(heros.getNom());
        }
    }
}
