package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.Objet;
import epic.domain.partie.Partie;

import java.util.Optional;

public class JeterObjet {

    private final DepotHeros herosDepot;
    private final RechercheHero rechercheHero;
    private final ActionsHorsCombat horsCombat;

    public JeterObjet(
            DepotHeros herosDepot,
            ActionsHorsCombat horsCombat
    ) {
        this.herosDepot = herosDepot;
        this.rechercheHero = null;
        this.horsCombat = horsCombat;
    }

    public JeterObjet(
            HeroRepository heroes,
            ActionsHorsCombat horsCombat
    ) {
        this.herosDepot = null;
        this.rechercheHero = new RechercheHero(heroes);
        this.horsCombat = horsCombat;
    }

    public void executer(CommandeObjet commande) {
        if (rechercheHero != null) {
            executerAvecHero(commande);
            return;
        }

        Heros heros = herosDepot.obtenirHeros(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        heros, "jeter un objet"
                );

        Objet objet = heros.retirerObjet(
                commande.objetId()
        );

        horsCombat.journaliser(
                partie,
                heros.getNom() + " jette " + objet.nom()
        );
    }

    private void executerAvecHero(
            CommandeObjet commande
    ) {
        Hero hero = rechercheHero.obtenir(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        hero, "jeter un objet"
                );

        Objet objet = hero.trouverObjet(
                commande.objetId()
        );

        hero.retirerObjet(objet.id());

        horsCombat.journaliser(
                partie,
                hero.getName().value()
                        + " jette " + objet.nom()
        );
    }
}