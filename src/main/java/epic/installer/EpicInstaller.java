package epic.installer;

import epic.api.erreur.ErreurInattendueMapper;
import epic.api.erreur.ErreurJeuMapper;
import epic.api.erreur.JsonInvalideMapper;
import epic.api.erreur.ValidationMapper;
import epic.api.inventaire.InventaireResource;
import epic.api.combat.AttaqueResource;
import epic.api.equipement.EquipementResource;
import epic.api.equipement.RetirerEquipementResource;
import epic.api.journal.JournalResource;
import epic.api.recompense.RecompensesResource;
import epic.api.repos.ReposResource;
import epic.application.inventaire.ActionsHorsCombat;
import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.EquiperObjet;
import epic.application.inventaire.EquiperArmeOuArmure;
import epic.application.inventaire.RetirerEquipement;
import epic.application.inventaire.JeterObjet;
import epic.application.inventaire.UtiliserPotion;
import epic.application.journal.ConsulterJournal;
import epic.application.recompense.AttribuerButin;
import epic.application.recompense.ConsulterButin;
import epic.application.recompense.RecupererRecompenses;
import epic.application.repos.EffectuerRepos;
import epic.domain.des.Des;
import epic.domain.heros.Equipement;
import epic.domain.heros.Potions;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.progression.ServiceProgression;
import epic.domain.progression.TableNiveaux;
import epic.domain.recompense.EnregistrementRecompenses;
import epic.infrastructure.DepotsMemoire;
import epic.infrastructure.Stockage;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

public class EpicInstaller {
    private final Stockage stockage;
    private final Des des;

    public EpicInstaller(Stockage stockage, Des des) {
        this.stockage = stockage;
        this.des = des;
    }

    public ResourceConfig installer(ResourceConfig config) {
        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(inventaire());
        config.register(attaque());
        config.register(equipementH7());
        config.register(retraitH8());
        config.register(new JournalResource(new ConsulterJournal(stockage.depots(), stockage.journal())));
        config.register(new ReposResource(new EffectuerRepos(stockage.depots(), stockage.depots(), stockage.journal())));
        config.register(recompenses());
        config.register(new ErreurJeuMapper());
        config.register(new ValidationMapper());
        config.register(new JsonInvalideMapper());
        config.register(new ErreurInattendueMapper());
        return config;
    }

    private InventaireResource inventaire() {
        DepotsMemoire depots = stockage.depots();
        ActionsHorsCombat horsCombat = new ActionsHorsCombat(depots, stockage.journal());
        return new InventaireResource(new ConsulterInventaire(depots),
                new EquiperObjet(depots, horsCombat, new Equipement(RestrictionsClasse.parDefaut())),
                new UtiliserPotion(depots, horsCombat, new Potions(des)),
                new JeterObjet(depots, horsCombat));
    }

    private EquipementResource equipementH7() {
        DepotsMemoire depots = stockage.depots();
        return new EquipementResource(new EquiperArmeOuArmure(
                depots, depots, stockage.journal(), new Equipement(RestrictionsClasse.parDefaut())),
                new ConsulterInventaire(depots));
    }

    private RetirerEquipementResource retraitH8() {
        DepotsMemoire depots = stockage.depots();
        return new RetirerEquipementResource(new RetirerEquipement(depots, depots, stockage.journal()),
                new ConsulterInventaire(depots));
    }

    private AttaqueResource attaque() {
        DepotsMemoire depots = stockage.depots();
        return new AttaqueResource(new epic.application.combat.AttaquerHeros(depots, depots, des,
                new ServiceProgression(TableNiveaux.parDefaut()), stockage.catalogue(), stockage.journal()));
    }

    private RecompensesResource recompenses() {
        DepotsMemoire depots = stockage.depots();
        EnregistrementRecompenses enregistrement = new EnregistrementRecompenses(stockage.catalogue(), stockage.registre());
        ServiceProgression progression = new ServiceProgression(TableNiveaux.parDefaut());
        return new RecompensesResource(
                new RecupererRecompenses(depots, depots, depots, enregistrement, progression, stockage.journal()),
                new ConsulterButin(depots, stockage.registre()),
                new AttribuerButin(depots, depots, stockage.registre(), stockage.journal()));
    }
}
