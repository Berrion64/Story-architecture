package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.Potions;
import epic.domain.partie.Partie;

import java.util.Optional;

public class UtiliserPotion {

    private final DepotHeros herosDepot;
    private final RechercheHero rechercheHero;
    private final ActionsHorsCombat horsCombat;
    private final Potions potions;

    public UtiliserPotion(
            DepotHeros herosDepot,
            ActionsHorsCombat horsCombat,
            Potions potions
    ) {
        this.herosDepot = herosDepot;
        this.rechercheHero = null;
        this.horsCombat = horsCombat;
        this.potions = potions;
    }

    public UtiliserPotion(
            HeroRepository heroes,
            ActionsHorsCombat horsCombat,
            Potions potions
    ) {
        this.herosDepot = null;
        this.rechercheHero = new RechercheHero(heroes);
        this.horsCombat = horsCombat;
        this.potions = potions;
    }

    public PotionOutput executer(CommandeObjet commande) {
        if (rechercheHero != null) {
            return executerAvecHero(commande);
        }

        Heros heros = herosDepot.obtenirHeros(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        heros, "utiliser une potion"
                );

        Potions.ResultatPotion resultat =
                potions.utiliserPotionSoin(
                        heros, commande.objetId()
                );

        horsCombat.journaliser(
                partie,
                heros.getNom()
                        + " boit une potion de soin et récupère "
                        + resultat.pvRendus() + " PV"
        );

        return new PotionOutput(
                resultat.jet(),
                resultat.pvRendus(),
                resultat.pvActuels()
        );
    }

    private PotionOutput executerAvecHero(
            CommandeObjet commande
    ) {
        Hero hero = rechercheHero.obtenir(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        hero, "utiliser une potion"
                );

        Potions.ResultatPotion resultat =
                potions.utiliserPotionSoin(
                        hero, commande.objetId()
                );

        horsCombat.journaliser(
                partie,
                hero.getName().value()
                        + " boit une potion de soin et récupère "
                        + resultat.pvRendus() + " PV"
        );

        return new PotionOutput(
                resultat.jet(),
                resultat.pvRendus(),
                resultat.pvActuels()
        );
    }
}