package epic;

import epic.domain.partie.Partie;
import epic.infrastructure.DepotsMemoire;
import epic.lobby.domain.HeroId;
import epic.lobby.infrastructure.ActiveGamesAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ActiveGamesAdapterTest {

    private DepotsMemoire depots;
    private ActiveGamesAdapter activeGames;

    private HeroId aria;
    private HeroId eldrin;
    private HeroId gandalf;

    @BeforeEach
    void setUp() {
        depots = new DepotsMemoire();
        activeGames = new ActiveGamesAdapter(depots);

        aria = new HeroId("hero-1");
        eldrin = new HeroId("hero-2");
        gandalf = new HeroId("hero-3");
    }

    @Test
    void herosSansPartieEstDisponible() {
        assertFalse(activeGames.isHeroInActiveGame(aria));
    }

    @Test
    void herosDansPartieActiveEstEngage() {
        creerPartie();

        assertTrue(activeGames.isHeroInActiveGame(aria));
    }

    @Test
    void tousLesHerosDuGroupeSontEngages() {
        creerPartie();

        assertTrue(activeGames.isHeroInActiveGame(aria));
        assertTrue(activeGames.isHeroInActiveGame(eldrin));
    }

    @Test
    void herosExterieurAuGroupeEstDisponible() {
        creerPartie();

        assertFalse(activeGames.isHeroInActiveGame(gandalf));
    }

    @Test
    void herosDansPartieTermineeEstDisponible() {
        Partie partie = creerPartie();

        partie.terminer();

        assertFalse(activeGames.isHeroInActiveGame(aria));
        assertFalse(activeGames.isHeroInActiveGame(eldrin));
    }

    @Test
    void herosPeutEtreEngageDansUneNouvellePartie() {
        Partie anciennePartie = creerPartie();

        anciennePartie.terminer();

        depots.sauver(
                new Partie(
                        "partie-2",
                        List.of(aria.value(), gandalf.value())
                )
        );

        assertTrue(activeGames.isHeroInActiveGame(aria));
        assertTrue(activeGames.isHeroInActiveGame(gandalf));
        assertFalse(activeGames.isHeroInActiveGame(eldrin));
    }

    private Partie creerPartie() {
        return depots.sauver(
                new Partie(
                        "partie-1",
                        List.of(aria.value(), eldrin.value())
                )
        );
    }
}