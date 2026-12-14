package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.Objet;
import epic.domain.partie.Partie;

import java.util.Optional;

public class JeterObjet {

    private final RechercheHero rechercheHero;
    private final ActionsHorsCombat horsCombat;

    public JeterObjet(
            HeroRepository heroes,
            ActionsHorsCombat horsCombat
    ) {
        this.rechercheHero = new RechercheHero(heroes);
        this.horsCombat = horsCombat;
    }

    public void executer(CommandeObjet commande) {
        Hero hero = rechercheHero.obtenir(
                commande.herosId()
        );

        Optional<Partie> partie =
                horsCombat.exigerHorsCombat(
                        hero, "jeter un objet"
                );

        Objet objet = hero.retirerObjet(
                commande.objetId()
        );

        horsCombat.journaliser(
                partie,
                hero.getName().value()
                        + " jette " + objet.nom()
        );
    }
}
