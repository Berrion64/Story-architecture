package epic.installer;

import epic.application.combat.GestionToursCombat;
import epic.application.combat.ModifierCombat;
import epic.api.erreur.ErreurInattendueMapper;
import epic.api.erreur.ErreurJeuMapper;
import epic.api.erreur.JsonInvalideMapper;
import epic.api.erreur.ValidationMapper;
import epic.api.inventaire.InventaireResource;
import epic.api.journal.JournalResource;
import epic.api.recompense.RecompensesResource;
import epic.api.partie.PartieResource;
import epic.application.partie.ConsulterPartie;
import epic.api.rencontre.RencontreResource;
import epic.application.rencontre.ConsulterRencontres;
import epic.application.rencontre.DemarrerRencontre;
import combat.domain.des.LanceurDeDes;
import epic.application.inventaire.ActionsHorsCombat;
import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.EquiperObjet;
import epic.application.inventaire.JeterObjet;
import epic.application.inventaire.UtiliserPotion;
import epic.application.journal.ConsulterJournal;
import epic.application.recompense.AttribuerButin;
import epic.application.recompense.ConsulterButin;
import epic.application.recompense.RecupererRecompenses;
import epic.api.combat.CombatResource;
import epic.application.combat.ConsulterCombat;
import epic.domain.des.Des;
import epic.domain.heros.Equipement;
import epic.domain.heros.Potions;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.progression.ServiceProgression;
import epic.domain.recompense.EnregistrementRecompenses;
import epic.domain.recompense.TableRecompenses;
import epic.infrastructure.RencontresRemporteesParCombat;
import epic.infrastructure.DepotsMemoire;
import epic.infrastructure.Stockage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import epic.application.inventaire.AutorisationInventaire;
import epic.domain.hero.repository.HeroRepository;
import epic.api.repos.ReposResource;
import epic.application.repos.EffectuerRepos;
import epic.application.partie.AutorisationPartie;

public class EpicInstaller {
    private final Stockage stockage;
    private final Des des;
    private final HeroRepository heroes;

    public ResourceConfig installerRepos(ResourceConfig config) {
        config.register(repos());

        return config;
    }

    private ReposResource repos() {
        return new ReposResource(
                new EffectuerRepos(
                        stockage.depots(),
                        heroes,
                        stockage.journal()
                ),
                new AutorisationPartie(
                        stockage.depots(),
                        heroes
                )
        );
    }

    public EpicInstaller(
            Stockage stockage,
            Des des,
            HeroRepository heroes
    ) {
        this.stockage = java.util.Objects.requireNonNull(stockage);
        this.des = java.util.Objects.requireNonNull(des);
        this.heroes = java.util.Objects.requireNonNull(heroes);
    }

    public ResourceConfig installer(ResourceConfig config) {
        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(inventaire());
        installerJournal(config);
        installerRecompenses(config);
        config.register(new ErreurJeuMapper());
        config.register(new ValidationMapper());
        config.register(new JsonInvalideMapper());
        config.register(new ErreurInattendueMapper());
        return config;
    }

    public ResourceConfig installerInventaire(ResourceConfig config) {
        java.util.Objects.requireNonNull(heroes);

        config.register(inventaire());
        config.register(new ErreurJeuMapper());

        return config;
    }

    private InventaireResource inventaire() {
        ActionsHorsCombat horsCombat =
                new ActionsHorsCombat(
                        stockage.depots(),
                        stockage.journal()
                );

        Equipement equipement = new Equipement(
                RestrictionsClasse.parDefaut()
        );

        return new InventaireResource(
                new ConsulterInventaire(heroes),
                new EquiperObjet(
                        heroes, horsCombat, equipement
                ),
                new UtiliserPotion(
                        heroes, horsCombat, new Potions(des)
                ),
                new JeterObjet(
                        heroes, horsCombat
                ),
                new AutorisationInventaire(heroes)
        );
    }

    public ResourceConfig installerJournal(ResourceConfig config) {
        java.util.Objects.requireNonNull(heroes);

        config.register(new JournalResource(
                new ConsulterJournal(stockage.depots(), stockage.journal()),
                new AutorisationPartie(stockage.depots(), heroes)
        ));

        return config;
    }

    public ResourceConfig installerRecompenses(ResourceConfig config) {
        java.util.Objects.requireNonNull(heroes);

        DepotsMemoire depots = stockage.depots();
        EnregistrementRecompenses enregistrement =
                new EnregistrementRecompenses(stockage.catalogue(), stockage.registre());

        config.register(new RecompensesResource(
                new RecupererRecompenses(
                        depots,
                        heroes,
                        new RencontresRemporteesParCombat(depots, depots, TableRecompenses.parDefaut()),
                        enregistrement,
                        new ServiceProgression(),
                        stockage.journal()
                ),
                new ConsulterButin(depots, stockage.registre()),
                new AttribuerButin(depots, heroes, stockage.registre(), stockage.journal()),
                new AutorisationPartie(depots, heroes)
        ));

        return config;
    }

    public ResourceConfig installerParties(ResourceConfig config) {
        java.util.Objects.requireNonNull(heroes);

        config.register(
                new PartieResource(
                        new ConsulterPartie(
                                stockage.depots(),
                                heroes
                        )
                )
        );

        return config;
    }
    public ResourceConfig installerRencontres(
            ResourceConfig config
    ) {
        java.util.Objects.requireNonNull(heroes);

        LanceurDeDes desCombat =
                (nb, faces, bonus) ->
                        des.roll(nb, faces, bonus).total();

        var remportees = new RencontresRemporteesParCombat(
                stockage.depots(),
                stockage.depots(),
                TableRecompenses.parDefaut()
        );

        var tours = new GestionToursCombat(
                stockage.depots(),
                remportees
        );

        config.register(
                new RencontreResource(
                        new ConsulterRencontres(
                                stockage.depots(),
                                remportees,
                                heroes
                        ),
                        new DemarrerRencontre(
                                stockage.depots(),
                                remportees,
                                heroes,
                                desCombat,
                                stockage.journal()
                        )
                )
        );

        config.register(
                new CombatResource(
                        new ConsulterCombat(
                                stockage.depots(),
                                heroes
                        ),
                        new ModifierCombat(
                                stockage.depots(),
                                heroes,
                                tours
                        )
                )
        );

        return config;
    }
}
