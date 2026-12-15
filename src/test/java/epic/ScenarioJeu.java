package epic;

import epic.application.inventaire.ActionsHorsCombat;
import epic.application.inventaire.ObjetOutput;
import epic.application.recompense.AttribuerButin;
import epic.application.recompense.AttribuerButinCommande;
import epic.application.recompense.ButinOutput;
import epic.application.recompense.ConsulterButin;
import epic.application.recompense.RecompensesOutput;
import epic.application.recompense.RecupererRecompenses;
import epic.application.recompense.RecupererRecompensesCommande;
import epic.application.repos.EffectuerRepos;
import epic.application.repos.EtatReposOutput;
import epic.domain.des.Des;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.Equipement;
import epic.domain.heros.Objet;
import epic.domain.heros.Potions;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.journal.Evenement;
import epic.domain.journal.Journal;
import epic.domain.journal.Pagination;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.progression.ServiceProgression;
import epic.domain.recompense.EnregistrementRecompenses;
import epic.domain.recompense.RegistreRecompenses;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.DepotsMemoire;
import epic.infrastructure.JournalMemoire;
import epic.infrastructure.RegistreRecompensesMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

final class ScenarioJeu {
    final DepotsMemoire depots = new DepotsMemoire();
    final InMemoryHeroRepository heroes = new InMemoryHeroRepository();
    final Journal journal = new JournalMemoire(Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
    final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();
    final Equipement equipement = new Equipement(RestrictionsClasse.parDefaut());
    final ServiceProgression progression = new ServiceProgression();
    private final RegistreRecompenses registre = new RegistreRecompensesMemoire();
    private final RecupererRecompenses recupererRecompenses = new RecupererRecompenses(depots, heroes, depots,
            new EnregistrementRecompenses(catalogue, registre), progression, journal);
    private final ConsulterButin consulterButin = new ConsulterButin(depots, registre);
    private final AttribuerButin attribuerButin = new AttribuerButin(depots, heroes, registre, journal);
    private final EffectuerRepos effectuerRepos = new EffectuerRepos(depots, heroes, journal);

    CasInventaire inventaire(Des des) {
        return new CasInventaire(heroes, new ActionsHorsCombat(depots, journal), equipement, new Potions(des));
    }

    RecompensesOutput recuperer(String partieId, String rencontreId) {
        return recupererRecompenses.executer(new RecupererRecompensesCommande(partieId, rencontreId));
    }

    List<ButinOutput> consulterButin(String partieId) {
        return consulterButin.executer(partieId);
    }

    ObjetOutput attribuer(String partieId, String butinId, String herosId) {
        return attribuerButin.executer(new AttribuerButinCommande(partieId, butinId, herosId));
    }

    List<EtatReposOutput> reposer(String partieId) {
        return effectuerRepos.executer(partieId);
    }

    Hero hero(HeroClass classe) {
        Hero hero = HeroMock.creer(classe);
        heroes.add(hero);
        return hero;
    }

    Partie partie(String partieId, Hero... groupe) {
        List<String> ids = Arrays.stream(groupe).map(hero -> hero.getId().toString()).toList();
        return depots.sauver(new Partie(partieId, ids));
    }

    Objet donner(Hero hero, String cle) {
        Objet objet = catalogue.creer(cle);
        hero.ajouterObjet(objet);
        return objet;
    }

    Rencontre rencontreRemportee(String partieId, String rencontreId, int xpTotal, String... butin) {
        Rencontre rencontre = new Rencontre(rencontreId, "Rencontre " + rencontreId, xpTotal, List.of(butin));
        depots.enregistrerRencontreRemportee(partieId, rencontre);
        return rencontre;
    }

    List<String> messagesDuJournal(String partieId) {
        return journal.consulter(partieId, new Pagination(0, Pagination.TAILLE_MAX)).elements().stream()
                .map(Evenement::message).toList();
    }
}
