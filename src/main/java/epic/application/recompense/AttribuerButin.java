package epic.application.recompense;

import epic.application.inventaire.ObjetOutput;
import epic.application.inventaire.RechercheHero;
import epic.domain.erreur.Exiger;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.partie.Partie;
import epic.domain.recompense.ButinEnAttente;
import epic.domain.recompense.HerosHorsGroupeException;
import epic.domain.recompense.RegistreRecompenses;

public class AttribuerButin {
    private final DepotParties parties;
    private final RechercheHero rechercheHero;
    private final RegistreRecompenses registre;
    private final Journal journal;

    public AttribuerButin(DepotParties parties, HeroRepository heroes, RegistreRecompenses registre,
                          Journal journal) {
        this.parties = parties;
        this.rechercheHero = new RechercheHero(heroes);
        this.registre = registre;
        this.journal = journal;
    }

    public ObjetOutput executer(AttribuerButinCommande commande) {
        Exiger.texte(commande.herosId(), "herosId");
        Partie partie = parties.obtenirPartie(commande.partieId());
        Hero hero = rechercheHero.obtenir(commande.herosId());
        exigerMembreDuGroupe(partie, hero);
        ButinEnAttente butin = registre.attribuer(partie.getId(), commande.butinId(), hero::ajouterObjet);
        journal.logEvenement(partie.getId(), hero.getName().value() + " reçoit " + butin.nomObjet());
        return ObjetOutput.de(butin.objet());
    }

    private static void exigerMembreDuGroupe(Partie partie, Hero hero) {
        if (!partie.contientHeros(hero.getId().toString())) {
            throw new HerosHorsGroupeException(hero.getName().value());
        }
    }
}
