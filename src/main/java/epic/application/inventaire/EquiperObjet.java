package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Equipable;
import epic.domain.heros.Equipement;
import epic.domain.heros.Heros;
import epic.domain.partie.Partie;

import java.util.Optional;

public class EquiperObjet {

    private final DepotHeros herosDepot;
    private final RechercheHero rechercheHero;
    private final ActionsHorsCombat horsCombat;
    private final Equipement equipement;

    public EquiperObjet(
            DepotHeros herosDepot,
            ActionsHorsCombat horsCombat,
            Equipement equipement
    ) {
        this.herosDepot = herosDepot;
        this.rechercheHero = null;
        this.horsCombat = horsCombat;
        this.equipement = equipement;
    }

    public EquiperObjet(
            HeroRepository heroes,
            ActionsHorsCombat horsCombat,
            Equipement equipement
    ) {
        this.herosDepot = null;
        this.rechercheHero = new RechercheHero(heroes);
        this.horsCombat = horsCombat;
        this.equipement = equipement;
    }

    public ObjetOutput executer(CommandeObjet commande) {
        if (rechercheHero != null) {
            return executerAvecHero(commande);
        }

        Heros heros = herosDepot.obtenirHeros(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        heros, "changer d'équipement"
                );

        Equipable equipable = equipement.equiper(
                heros, commande.objetId()
        );

        horsCombat.journaliser(
                partie,
                heros.getNom() + " équipe " + equipable.nom()
        );

        return ObjetOutput.de(equipable);
    }

    private ObjetOutput executerAvecHero(
            CommandeObjet commande
    ) {
        Hero hero = rechercheHero.obtenir(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        hero, "changer d'équipement"
                );

        Equipable equipable = equipement.equiper(
                hero, commande.objetId()
        );

        horsCombat.journaliser(
                partie,
                hero.getName().value()
                        + " équipe " + equipable.nom()
        );

        return ObjetOutput.de(equipable);
    }
}