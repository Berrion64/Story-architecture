package epic.recompenses;

import epic.journal.Journal;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.ports.RencontresRemportees;
import epic.progression.ServiceProgression;
import epic.progression.ServiceProgression.NiveauGagne;
import epic.progression.ServiceProgression.ResultatXp;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;

/**
 * « Récupérer les récompenses » d'une rencontre remportée (§15 et §18 du PDF), une seule fois par rencontre :
 * l'expérience est distribuée également aux héros du groupe, et le butin est mis en attente d'attribution.
 * <p>
 * L'expérience et le butin viennent du SERVEUR (la rencontre remportée, fournie par D), jamais du client.
 */
public class ServiceRecompenses {

    public record Resultat(List<ResultatXp> experience, List<ButinVue> butin) {}

    private final DepotParties parties;
    private final DepotHeros herosDepot;
    private final RencontresRemportees rencontres;
    private final ServiceProgression progression;
    private final ServiceButin butin;
    private final Journal journal;

    public ServiceRecompenses(DepotParties parties, DepotHeros herosDepot, RencontresRemportees rencontres,
                              ServiceProgression progression, ServiceButin butin, Journal journal) {
        this.parties = parties;
        this.herosDepot = herosDepot;
        this.rencontres = rencontres;
        this.progression = progression;
        this.butin = butin;
        this.journal = journal;
    }

    public Resultat recuperer(String partieId, String rencontreId) {
        Partie partie = parties.obtenirPartie(partieId);
        Rencontre rencontre = trouverRencontreRemportee(partieId, rencontreId);
        List<Heros> participants = herosDepot.obtenirGroupe(partie.getGroupe());
        // Tout ce qui peut échouer est fait AVANT la première modification : pas d'état à moitié appliqué.
        List<ButinEnAttente> butinObtenu = butin.enregistrerRecompense(partieId, rencontre);
        List<ResultatXp> experience = progression.distribuerXp(participants, rencontre.xpTotal());
        journaliser(partieId, rencontre, experience, butinObtenu);
        return new Resultat(experience, butinObtenu.stream().map(ButinVue::de).toList());
    }

    private Rencontre trouverRencontreRemportee(String partieId, String rencontreId) {
        return rencontres.trouver(partieId, rencontreId).orElseThrow(() -> new ErreurJeu(
                CodeErreur.RENCONTRE_NON_REMPORTEE,
                "Aucune rencontre remportée « " + rencontreId + " » dans cette partie"));
    }

    private void journaliser(String partieId, Rencontre rencontre, List<ResultatXp> experience,
                             List<ButinEnAttente> butinObtenu) {
        journal.logEvenement(partieId, "Les héros récupèrent les récompenses de « " + rencontre.nom() + " »");
        experience.forEach(xp -> journaliserExperience(partieId, xp));
        butinObtenu.forEach(objet -> journaliserButin(partieId, objet));
    }

    private void journaliserButin(String partieId, ButinEnAttente objet) {
        journal.logEvenement(partieId, "Butin obtenu : " + objet.objet().nom() + " (à attribuer à un héros)");
    }

    private void journaliserExperience(String partieId, ResultatXp xp) {
        journal.logEvenement(partieId, xp.herosNom() + " gagne " + xp.xpGagne() + " XP");
        for (NiveauGagne niveau : xp.niveauxGagnes()) {
            journal.logEvenement(partieId, xp.herosNom() + " passe au niveau " + niveau.niveau()
                    + " (+" + niveau.pvMaxGagnes() + " PV max)");
        }
    }
}
