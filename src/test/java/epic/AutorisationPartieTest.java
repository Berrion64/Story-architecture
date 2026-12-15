package epic;

import epic.application.partie.AutorisationPartie;
import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.partie.Partie;
import epic.domain.partie.PartieIntrouvableException;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.DepotsMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AutorisationPartieTest {

    private DepotsMemoire depots;
    private HeroRepository heroes;
    private AutorisationPartie autorisation;

    private PlayerId joueur1;
    private PlayerId joueur2;
    private PlayerId joueurExterieur;

    private Partie partie;

    @BeforeEach
    void preparer() {
        depots = new DepotsMemoire();
        heroes = new InMemoryHeroRepository();

        joueur1 = PlayerId.generate();
        joueur2 = PlayerId.generate();
        joueurExterieur = PlayerId.generate();

        Hero guerrier = creerHero(joueur1, "Aria");
        Hero autreGuerrier = creerHero(joueur2, "Eldrin");

        creerHero(joueurExterieur, "Gandalf");

        partie = new Partie(
                "partie-1",
                List.of(
                        guerrier.getId().toString(),
                        autreGuerrier.getId().toString()
                )
        );

        depots.sauver(partie);

        autorisation = new AutorisationPartie(
                depots,
                heroes
        );
    }

    @Test
    void autorisePremierMembreDuGroupe() {
        assertDoesNotThrow(
                () -> autorisation.verifier(
                        joueur1,
                        partie.getId()
                )
        );
    }

    @Test
    void autoriseDeuxiemeMembreDuGroupe() {
        assertDoesNotThrow(
                () -> autorisation.verifier(
                        joueur2,
                        partie.getId()
                )
        );
    }

    @Test
    void refuseJoueurExterieurAuGroupe() {
        assertThrows(
                ForbiddenActionException.class,
                () -> autorisation.verifier(
                        joueurExterieur,
                        partie.getId()
                )
        );
    }

    @Test
    void refuseJoueurSansHeros() {
        PlayerId joueurSansHeros = PlayerId.generate();

        assertThrows(
                ForbiddenActionException.class,
                () -> autorisation.verifier(
                        joueurSansHeros,
                        partie.getId()
                )
        );
    }

    @Test
    void refuseJoueurNonAuthentifie() {
        assertThrows(
                NotAuthenticatedException.class,
                () -> autorisation.verifier(
                        null,
                        partie.getId()
                )
        );
    }

    @Test
    void refusePartieInconnue() {
        assertThrows(
                PartieIntrouvableException.class,
                () -> autorisation.verifier(
                        joueur1,
                        "partie-inconnue"
                )
        );
    }

    @Test
    void verifieAuthentificationAvantExistencePartie() {
        assertThrows(
                NotAuthenticatedException.class,
                () -> autorisation.verifier(
                        null,
                        "partie-inconnue"
                )
        );
    }

    @Test
    void autoriseConsultationPartieTerminee() {
        partie.terminer();

        assertDoesNotThrow(
                () -> autorisation.verifier(
                        joueur1,
                        partie.getId()
                )
        );
    }

    private Hero creerHero(
            PlayerId proprietaire,
            String nom
    ) {
        Hero hero = new HeroFactory().create(
                proprietaire,
                new HeroName(nom),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(
                        14, 14, 14, 10, 10, 10
                )
        );

        heroes.add(hero);

        return hero;
    }
}