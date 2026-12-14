package epic.application.recompense;

import epic.application.inventaire.RechercheHero;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.partie.RencontresRemportees;
import epic.domain.progression.ServiceProgression;
import epic.domain.progression.ServiceProgression.NiveauGagne;
import epic.domain.progression.ServiceProgression.ResultatXp;
import epic.domain.recompense.ButinEnAttente;
import epic.domain.recompense.EnregistrementRecompenses;
import epic.domain.recompense.RencontreNonRemporteeException;

import java.util.List;

public class RecupererRecompenses {
    private final DepotParties parties;
    private final RechercheHero rechercheHero;
    private final RencontresRemportees rencontres;
    private final EnregistrementRecompenses enregistrement;
    private final ServiceProgression progression;
    private final Journal journal;

    public RecupererRecompenses(DepotParties parties, HeroRepository heroes, RencontresRemportees rencontres,
                                EnregistrementRecompenses enregistrement, ServiceProgression progression,
                                Journal journal) {
        this.parties = parties;
        this.rechercheHero = new RechercheHero(heroes);
        this.rencontres = rencontres;
        this.enregistrement = enregistrement;
        this.progression = progression;
        this.journal = journal;
    }

    public RecompensesOutput executer(RecupererRecompensesCommande commande) {
        Partie partie = parties.obtenirPartie(commande.partieId());
        Rencontre rencontre = trouverRencontreRemportee(commande);
        List<Hero> participants = partie.getGroupe().stream().map(rechercheHero::obtenir).toList();
        List<ButinEnAttente> butin = enregistrement.enregistrer(partie.getId(), rencontre);
        List<ResultatXp> experience = progression.distribuerXp(participants, rencontre.xpTotal());
        journaliser(partie.getId(), rencontre, experience, butin);
        return new RecompensesOutput(experience.stream().map(ExperienceOutput::de).toList(),
                butin.stream().map(ButinOutput::de).toList());
    }

    private Rencontre trouverRencontreRemportee(RecupererRecompensesCommande commande) {
        return rencontres.trouver(commande.partieId(), commande.rencontreId())
                .orElseThrow(() -> new RencontreNonRemporteeException(commande.rencontreId()));
    }

    private void journaliser(String partieId, Rencontre rencontre, List<ResultatXp> experience,
                             List<ButinEnAttente> butin) {
        journal.logEvenement(partieId, "Les héros récupèrent les récompenses de « " + rencontre.nom() + " »");
        experience.forEach(xp -> journaliserExperience(partieId, xp));
        butin.forEach(objet -> journal.logEvenement(partieId,
                "Butin obtenu : " + objet.nomObjet() + " (à attribuer à un héros)"));
    }

    private void journaliserExperience(String partieId, ResultatXp xp) {
        journal.logEvenement(partieId, xp.herosNom() + " gagne " + xp.xpGagne() + " XP");
        for (NiveauGagne niveau : xp.niveauxGagnes()) {
            journal.logEvenement(partieId, xp.herosNom() + " passe au niveau " + niveau.niveau()
                    + " (+" + niveau.pvMaxGagnes() + " PV max)");
        }
    }
}
