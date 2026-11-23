package epic;

import epic.inventaire.CatalogueMemoire;
import epic.inventaire.CatalogueObjets;
import epic.inventaire.Equipement;
import epic.inventaire.Potions;
import epic.inventaire.RestrictionsClasse;
import epic.inventaire.ServiceInventaire;
import epic.journal.Evenement;
import epic.journal.Journal;
import epic.journal.JournalMemoire;
import epic.mock.DepotsMemoire;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.progression.ServiceProgression;
import epic.progression.TableNiveaux;
import epic.recompenses.RegistreRecompenses;
import epic.recompenses.ServiceButin;
import epic.recompenses.ServiceRecompenses;
import epic.repos.ServiceRepos;
import epic.shared.Des;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

/** Décor de test : les vrais services de E assemblés comme dans {@code ConfigDomaine}, avec des dépôts en mémoire. */
final class ScenarioJeu {
    final DepotsMemoire depots = new DepotsMemoire();
    final Journal journal = new JournalMemoire(Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC));
    final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();
    final Equipement equipement = new Equipement(RestrictionsClasse.parDefaut());
    final ServiceProgression progression = new ServiceProgression(TableNiveaux.parDefaut());
    final ServiceButin butin = new ServiceButin(catalogue, new RegistreRecompenses(), depots, depots, journal);
    final ServiceRecompenses recompenses =
            new ServiceRecompenses(depots, depots, depots, progression, butin, journal);
    final ServiceRepos repos = new ServiceRepos(depots, depots, journal);

    ServiceInventaire serviceInventaire(Des des) {
        return new ServiceInventaire(depots, depots, equipement, new Potions(des), journal);
    }

    /** Crée un héros de cette classe et l'enregistre. */
    Heros heros(ClasseHeros classe) {
        return depots.sauver(HerosMock.creer(classe));
    }

    /** Crée une partie dont le groupe est formé de ces héros. */
    Partie partie(String partieId, Heros... groupe) {
        List<String> ids = Arrays.stream(groupe).map(Heros::getId).toList();
        return depots.sauver(new Partie(partieId, ids));
    }

    /** Met un exemplaire de l'objet dans l'inventaire du héros. */
    Objet donner(Heros heros, String cle) {
        Objet objet = catalogue.creer(cle);
        heros.getInventaire().ajouter(objet);
        return objet;
    }

    /** Déclare une rencontre remportée dans la partie (rôle de D). */
    Rencontre rencontreRemportee(String partieId, String rencontreId, int xpTotal, String... butin) {
        Rencontre rencontre = new Rencontre(rencontreId, "Rencontre " + rencontreId, xpTotal, List.of(butin));
        depots.enregistrerRencontreRemportee(partieId, rencontre);
        return rencontre;
    }

    List<String> messagesDuJournal(String partieId) {
        return journal.consulter(partieId).stream().map(Evenement::message).toList();
    }
}
