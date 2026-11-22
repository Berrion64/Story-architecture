package epic.web;

import epic.inventaire.CatalogueMemoire;
import epic.inventaire.CatalogueObjets;
import epic.inventaire.Equipement;
import epic.inventaire.EquipementInitial;
import epic.inventaire.Potions;
import epic.inventaire.RestrictionsClasse;
import epic.inventaire.ServiceInventaire;
import epic.journal.Journal;
import epic.journal.JournalMemoire;
import epic.journal.ServiceJournal;
import epic.ports.DepotHeros;
import epic.ports.DepotParties;
import epic.ports.RencontresRemportees;
import epic.progression.ServiceProgression;
import epic.progression.TableNiveaux;
import epic.recompenses.RegistreRecompenses;
import epic.recompenses.ServiceButin;
import epic.recompenses.ServiceRecompenses;
import epic.repos.ServiceRepos;
import epic.shared.Des;
import epic.shared.DesAleatoires;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Assemblage des classes du domaine E (inventaire, progression, récompenses, repos, journal).
 * Le domaine ne contient aucune annotation Spring : c'est ici, et seulement ici, qu'on branche les dépendances.
 */
@Configuration
public class ConfigDomaine {

    // --- Modules communs (étape 0) ---
    @Bean Clock horloge() { return Clock.systemUTC(); }
    @Bean Des des() { return new DesAleatoires(); }

    // --- Journal : livré en premier à B, C et D ---
    @Bean Journal journal(Clock horloge) { return new JournalMemoire(horloge); }
    @Bean ServiceJournal serviceJournal(DepotParties parties, Journal journal) {
        return new ServiceJournal(parties, journal);
    }

    // --- Inventaire et équipement ---
    @Bean CatalogueObjets catalogueObjets() { return CatalogueMemoire.parDefaut(); }
    @Bean RestrictionsClasse restrictionsClasse() { return RestrictionsClasse.parDefaut(); }
    @Bean Equipement equipement(RestrictionsClasse restrictions) { return new Equipement(restrictions); }
    @Bean Potions potions(Des des) { return new Potions(des); }
    @Bean EquipementInitial equipementInitial(CatalogueObjets catalogue, Equipement equipement) {
        return new EquipementInitial(catalogue, equipement);
    }
    @Bean ServiceInventaire serviceInventaire(DepotHeros heros, DepotParties parties, Equipement equipement,
                                              Potions potions, Journal journal) {
        return new ServiceInventaire(heros, parties, equipement, potions, journal);
    }

    // --- Progression et récompenses ---
    @Bean TableNiveaux tableNiveaux() { return TableNiveaux.parDefaut(); }
    @Bean ServiceProgression serviceProgression(TableNiveaux table) { return new ServiceProgression(table); }
    @Bean RegistreRecompenses registreRecompenses() { return new RegistreRecompenses(); }
    @Bean ServiceButin serviceButin(CatalogueObjets catalogue, RegistreRecompenses registre, DepotParties parties,
                                    DepotHeros heros, Journal journal) {
        return new ServiceButin(catalogue, registre, parties, heros, journal);
    }
    @Bean ServiceRecompenses serviceRecompenses(DepotParties parties, DepotHeros heros,
                                                RencontresRemportees rencontres, ServiceProgression progression,
                                                ServiceButin butin, Journal journal) {
        return new ServiceRecompenses(parties, heros, rencontres, progression, butin, journal);
    }

    // --- Repos ---
    @Bean ServiceRepos serviceRepos(DepotParties parties, DepotHeros heros, Journal journal) {
        return new ServiceRepos(parties, heros, journal);
    }
}
