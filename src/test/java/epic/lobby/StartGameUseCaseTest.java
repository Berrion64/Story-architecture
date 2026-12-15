package epic.lobby;

import epic.domain.partie.Partie;
import epic.infrastructure.DepotsMemoire;
import epic.lobby.application.StartGameUseCase;
import epic.lobby.application.StartedGameOutput;
import epic.lobby.domain.*;
import epic.lobby.infrastructure.ActiveGamesAdapter;
import epic.lobby.infrastructure.GameCreatorAdapter;
import epic.lobby.infrastructure.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class StartGameUseCaseTest {

    private final InMemoryLobbyRepository lobbies =
            new InMemoryLobbyRepository();

    private final DepotsMemoire parties =
            new DepotsMemoire();

    private final ActiveGamesAdapter activeGames =
            new ActiveGamesAdapter(parties);

    private final StartGameUseCase useCase =
            new StartGameUseCase(
                    lobbies,
                    activeGames,
                    new GameCreatorAdapter(parties)
            );

    private Lobby lobby;

    @BeforeEach
    void preparer() {
        lobby = Lobby.open(LOBBY, ARIA);

        lobby.selectHero(ARIA, THORIN, activeGames);

        lobbies.save(lobby);
    }

    @Test
    void demarrerAvecUnSeulJoueur() {
        StartedGameOutput output =
                useCase.execute(LOBBY, ARIA);

        assertEquals(1, output.heroes().size());
        assertEquals(LOBBY.value(), output.lobbyId());
        assertEquals(LobbyState.STARTED, lobby.state());
    }

    @Test
    void demarrerAvecDeuxJoueurs() {
        lobby.join(BRAM);
        lobby.selectHero(BRAM, ELDRIN, activeGames);

        StartedGameOutput output =
                useCase.execute(LOBBY, ARIA);

        assertEquals(2, output.heroes().size());

        Partie partie = parties.obtenirPartie(output.id());

        assertEquals(
                List.of(
                        THORIN.id().value(),
                        ELDRIN.id().value()
                ),
                partie.getGroupe()
        );
    }

    @Test
    void partieEstEnregistree() {
        StartedGameOutput output =
                useCase.execute(LOBBY, ARIA);

        assertTrue(
                parties.trouverPartie(output.id()).isPresent()
        );
    }

    @Test
    void herosEstEngageDansLaPartie() {
        useCase.execute(LOBBY, ARIA);

        assertTrue(
                activeGames.isHeroInActiveGame(THORIN.id())
        );
    }

    @Test
    void seulLHotePeutDemarrer() {
        lobby.join(BRAM);
        lobby.selectHero(BRAM, ELDRIN, activeGames);

        assertThrows(
                NotHostException.class,
                () -> useCase.execute(LOBBY, BRAM)
        );

        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test
    void tousLesJoueursDoiventEtrePrets() {
        lobby.join(BRAM);

        assertThrows(
                PlayersNotReadyException.class,
                () -> useCase.execute(LOBBY, ARIA)
        );

        assertEquals(LobbyState.OPEN, lobby.state());
        assertFalse(
                activeGames.isHeroInActiveGame(THORIN.id())
        );
    }

    @Test
    void impossibleDeDemarrerDeuxFois() {
        useCase.execute(LOBBY, ARIA);

        assertThrows(
                GameAlreadyStartedException.class,
                () -> useCase.execute(LOBBY, ARIA)
        );
    }

    @Test
    void impossibleDeDemarrerAvecUnHerosDejaEngage() {
        parties.sauver(
                new Partie(
                        "g-existante",
                        List.of(THORIN.id().value())
                )
        );

        assertThrows(
                HeroInGameException.class,
                () -> useCase.execute(LOBBY, ARIA)
        );

        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test
    void impossibleDeRejoindreApresDemarrage() {
        useCase.execute(LOBBY, ARIA);

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.join(BRAM)
        );
    }

    @Test
    void impossibleDeQuitterApresDemarrage() {
        useCase.execute(LOBBY, ARIA);

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.leave(ARIA)
        );
    }

    @Test
    void impossibleDeChangerDeHerosApresDemarrage() {
        useCase.execute(LOBBY, ARIA);

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.selectHero(
                        ARIA, THORIN, activeGames
                )
        );
    }

    @Test
    void nouvellePartieSansCombatActif() {
        StartedGameOutput output =
                useCase.execute(LOBBY, ARIA);

        Partie partie = parties.obtenirPartie(output.id());

        assertFalse(partie.estEnCombat());
        assertFalse(partie.estTerminee());
    }

    @Test
    void lobbyInexistantEstRefuse() {
        assertThrows(
                LobbyNotFoundException.class,
                () -> useCase.execute(
                        new LobbyId("l-inconnu"),
                        ARIA
                )
        );
    }
}