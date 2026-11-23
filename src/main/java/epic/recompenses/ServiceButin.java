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
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;

/**
 * Butin des rencontres (§15 du PDF) : une rencontre remportée peut fournir des potions, des armes ou des armures.
 * Les JOUEURS attribuent chaque objet au héros de leur choix; l'objet est alors ajouté à son inventaire.
 * Si l'inventaire du héros choisi est plein, l'objet reste en attente et peut être donné à un autre héros.
 */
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

    /**
     * Enregistre les récompenses d'une rencontre : la marque « récupérée » et met son butin en attente.
     * Tout le butin est créé AVANT d'enregistrer quoi que ce soit : une clé inconnue ne laisse aucune trace.
     */
    public List<ButinEnAttente> enregistrerRecompense(String partieId, Rencontre rencontre) {
        if (registre.estRecuperee(partieId, rencontre.id())) {
            throw dejaRecuperee(rencontre);
        }
        List<Objet> objets = rencontre.butin().stream().map(catalogue::creer).toList();
        return registre.enregistrerSiNouvelle(partieId, rencontre.id(), objets)
                .orElseThrow(() -> dejaRecuperee(rencontre));
    }

    public List<ButinEnAttente> consulter(String partieId) {
        parties.obtenirPartie(partieId);
        return registre.butinEnAttente(partieId);
    }

    public ObjetVue attribuer(String partieId, String butinId, String herosId) {
        verifierParametre(herosId);
        Partie partie = parties.obtenirPartie(partieId);
        Heros heros = herosDepot.obtenirHeros(herosId);
        verifierDansLeGroupe(partie, heros);
        ButinEnAttente butin = registre.attribuer(partieId, butinId, heros.getInventaire()::ajouter);
        journal.logEvenement(partieId, heros.getNom() + " reçoit " + butin.objet().nom());
        return ObjetVue.de(butin.objet());
    }

    /** La vérification est refaite par le registre au moment d'enregistrer : deux requêtes simultanées échouent proprement. */
    private static ErreurJeu dejaRecuperee(Rencontre rencontre) {
        return new ErreurJeu(CodeErreur.RECOMPENSE_DEJA_RECUPEREE,
                "Les récompenses de « " + rencontre.nom() + " » ont déjà été récupérées");
    }

    private void verifierParametre(String herosId) {
        if (herosId == null || herosId.isBlank()) {
            throw new ErreurJeu(CodeErreur.PARAMETRE_INVALIDE, "Paramètre « herosId » requis");
        }
    }

    private void verifierDansLeGroupe(Partie partie, Heros heros) {
        if (!partie.getGroupe().contains(heros.getId())) {
            throw new ErreurJeu(CodeErreur.HEROS_HORS_GROUPE,
                    heros.getNom() + " ne fait pas partie du groupe de cette partie");
        }
    }
}
