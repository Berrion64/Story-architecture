package epic.game.application;

import epic.game.application.port.HeroGateway;
import epic.game.application.port.LobbyGateway;
import epic.game.application.port.LobbyMemberSnapshot;
import epic.game.application.port.LobbySnapshot;
import epic.game.domain.*;
import epic.game.domain.NotEnoughPlayersException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StartGameUseCaseTest {

    private static final String LOBBY_ID = "l-1";
    private static final String HOST_ID = "p-1";
    private static final String SECOND_PLAYER_ID = "p-2";
    private static final GameId GAME_ID = new GameId("g-1");

    @Mock
    private GameRepository gameRepository;

    @Mock
    private LobbyGateway lobbyGateway;

    @Mock
    private HeroGateway heroGateway;

    @Mock
    private GameIdGenerator gameIdGenerator;

    private StartGameUseCase useCase;
    private StartGameCommand command;
    private LobbySnapshot lobby;
    private GameParticipant firstParticipant;
    private GameParticipant secondParticipant;

    @BeforeEach
    void setUp() {
        useCase = new StartGameUseCase(
                gameRepository,
                lobbyGateway,
                heroGateway,
                gameIdGenerator
        );

        command = new StartGameCommand(LOBBY_ID, HOST_ID);

        lobby = new LobbySnapshot(
                LOBBY_ID,
                HOST_ID,
                false,
                List.of(
                        new LobbyMemberSnapshot(HOST_ID, "h-1"),
                        new LobbyMemberSnapshot(SECOND_PLAYER_ID, "h-2")
                )
        );

        firstParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                HOST_ID,
                2,
                new HitPoints(5, 24)
        );

        secondParticipant = new GameParticipant(
                "h-2",
                "Eldrin",
                SECOND_PLAYER_ID,
                1,
                new HitPoints(3, 10)
        );
    }

    @Test
    void givenReadyLobby_whenStartingGame_thenCreatesGame() {
        prepareSuccessfulStart();

        Game game = useCase.execute(command);

        assertThat(game.id()).isEqualTo(GAME_ID);
        assertThat(game.lobbyId()).isEqualTo(LOBBY_ID);
        assertThat(game.mode()).isEqualTo(GameMode.FREE_FOR_ALL);
        assertThat(game.state()).isEqualTo(GameState.IN_PROGRESS);
        assertThat(game.winnerHeroId()).isNull();
    }

    @Test
    void givenSelectedHeroes_whenStartingGame_thenContainsSelectedHeroes() {
        prepareSuccessfulStart();

        Game game = useCase.execute(command);

        assertThat(game.participants()).containsExactly(
                firstParticipant.restoreHitPoints(),
                secondParticipant.restoreHitPoints()
        );
    }

    @Test
    void givenInjuredHeroes_whenStartingGame_thenRestoresHitPoints() {
        prepareSuccessfulStart();

        Game game = useCase.execute(command);

        assertThat(game.participants().get(0).hitPoints())
                .isEqualTo(HitPoints.full(24));

        assertThat(game.participants().get(1).hitPoints())
                .isEqualTo(HitPoints.full(10));
    }

    @Test
    void givenReadyLobby_whenStartingGame_thenSavesGame() {
        prepareSuccessfulStart();

        Game game = useCase.execute(command);

        verify(gameRepository).save(game);
    }

    @Test
    void givenReadyLobby_whenStartingGame_thenRequestsLobbyLock() {
        prepareSuccessfulStart();

        useCase.execute(command);

        verify(lobbyGateway).markGameStarted(LOBBY_ID);
    }

    @Test
    void givenReadyLobby_whenStartingGame_thenGeneratesGameId() {
        prepareSuccessfulStart();

        useCase.execute(command);

        verify(gameIdGenerator).generate();
    }

    @Test
    void givenUnknownLobby_whenStartingGame_thenThrowsException() {
        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                LobbyNotFoundException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenNonHostPlayer_whenStartingGame_thenThrowsException() {
        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        StartGameCommand nonHostCommand =
                new StartGameCommand(LOBBY_ID, SECOND_PLAYER_ID);

        assertThrows(
                NotHostException.class,
                () -> useCase.execute(nonHostCommand)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenStartedLobby_whenStartingGame_thenThrowsException() {
        LobbySnapshot startedLobby = new LobbySnapshot(
                LOBBY_ID,
                HOST_ID,
                true,
                lobby.members()
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(startedLobby));

        assertThrows(
                GameAlreadyStartedException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenExistingGame_whenStartingGame_thenThrowsException() {
        Game existingGame = new Game(
                GAME_ID,
                LOBBY_ID,
                List.of(firstParticipant, secondParticipant)
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.of(existingGame));

        assertThrows(
                GameAlreadyStartedException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenPlayerWithoutHero_whenStartingGame_thenThrowsException() {
        LobbySnapshot incompleteLobby = new LobbySnapshot(
                LOBBY_ID,
                HOST_ID,
                false,
                List.of(
                        new LobbyMemberSnapshot(HOST_ID, "h-1"),
                        new LobbyMemberSnapshot(SECOND_PLAYER_ID, null)
                )
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(incompleteLobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                PlayersNotReadyException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
        verifyNoInteractions(heroGateway);
    }

    @Test
    void givenMissingHero_whenStartingGame_thenThrowsException() {
        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.empty());

        when(heroGateway.findById("h-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                PlayersNotReadyException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenHeroOwnedByAnotherPlayer_whenStartingGame_thenThrowsException() {
        GameParticipant invalidParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-99",
                2,
                HitPoints.full(24)
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.empty());

        when(heroGateway.findById("h-1"))
                .thenReturn(Optional.of(invalidParticipant));

        assertThrows(
                PlayersNotReadyException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    @Test
    void givenIncorrectHeroId_whenStartingGame_thenThrowsException() {
        GameParticipant incorrectHero = new GameParticipant(
                "h-99",
                "Thorin",
                HOST_ID,
                2,
                HitPoints.full(24)
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.empty());

        when(heroGateway.findById("h-1"))
                .thenReturn(Optional.of(incorrectHero));

        assertThrows(
                PlayersNotReadyException.class,
                () -> useCase.execute(command)
        );

        verifyGameNotCreated();
    }

    private void prepareSuccessfulStart() {
        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId(LOBBY_ID))
                .thenReturn(Optional.empty());

        when(heroGateway.findById("h-1"))
                .thenReturn(Optional.of(firstParticipant));

        when(heroGateway.findById("h-2"))
                .thenReturn(Optional.of(secondParticipant));

        when(gameIdGenerator.generate())
                .thenReturn(GAME_ID);
    }

    private void verifyGameNotCreated() {
        verify(gameRepository, never()).save(any(Game.class));
        verify(lobbyGateway, never()).markGameStarted(anyString());
        verifyNoInteractions(gameIdGenerator);
    }

    @Test
    void givenOnlyHostInLobby_whenStartingGame_thenThrowsNotEnoughPlayersException() {
        LobbySnapshot lobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1")
                )
        );

        when(lobbyGateway.findById("l-1"))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId("l-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                NotEnoughPlayersException.class,
                () -> useCase.execute(
                        new StartGameCommand("l-1", "p-1")
                )
        );
    }

    @Test
    void givenOnlyHostInLobby_whenStartIsRefused_thenLobbyRemainsOpen() {
        LobbySnapshot lobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1")
                )
        );

        when(lobbyGateway.findById("l-1"))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId("l-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                NotEnoughPlayersException.class,
                () -> useCase.execute(
                        new StartGameCommand("l-1", "p-1")
                )
        );

        verify(lobbyGateway, never()).markGameStarted(anyString());
    }

    @Test
    void givenOnlyHostInLobby_whenStartIsRefused_thenGameIsNotSaved() {
        LobbySnapshot lobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1")
                )
        );

        when(lobbyGateway.findById("l-1"))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId("l-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                NotEnoughPlayersException.class,
                () -> useCase.execute(
                        new StartGameCommand("l-1", "p-1")
                )
        );

        verify(gameRepository, never()).save(any(Game.class));
    }

    @Test
    void givenOnlyHostInLobby_whenStartIsRefused_thenGameIdIsNotGenerated() {
        LobbySnapshot lobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1")
                )
        );

        when(lobbyGateway.findById("l-1"))
                .thenReturn(Optional.of(lobby));

        when(gameRepository.findByLobbyId("l-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                NotEnoughPlayersException.class,
                () -> useCase.execute(
                        new StartGameCommand("l-1", "p-1")
                )
        );

        verifyNoInteractions(gameIdGenerator);
    }

    @Test
    void givenSecondPlayerJoinsAfterRefusal_whenStartingAgain_thenCreatesGame() {
        LobbySnapshot singlePlayerLobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1")
                )
        );

        LobbySnapshot twoPlayerLobby = new LobbySnapshot(
                "l-1",
                "p-1",
                false,
                List.of(
                        new LobbyMemberSnapshot("p-1", "h-1"),
                        new LobbyMemberSnapshot("p-2", "h-2")
                )
        );

        when(lobbyGateway.findById(LOBBY_ID))
                .thenReturn(Optional.of(singlePlayerLobby))
                .thenReturn(Optional.of(twoPlayerLobby));

        when(gameRepository.findByLobbyId("l-1"))
                .thenReturn(Optional.empty());

        StartGameCommand command = new StartGameCommand(
                "l-1",
                "p-1"
        );

        assertThrows(
                NotEnoughPlayersException.class,
                () -> useCase.execute(command)
        );

        verify(lobbyGateway, never()).markGameStarted(anyString());

        when(heroGateway.findById("h-1"))
                .thenReturn(Optional.of(
                        new GameParticipant(
                                "h-1",
                                "Thorin",
                                "p-1",
                                2,
                                HitPoints.full(24)
                        )
                ));

        when(heroGateway.findById("h-2"))
                .thenReturn(Optional.of(
                        new GameParticipant(
                                "h-2",
                                "Eldrin",
                                "p-2",
                                1,
                                HitPoints.full(10)
                        )
                ));

        when(gameIdGenerator.generate())
                .thenReturn(new GameId("g-1"));

        Game game = useCase.execute(command);

        assertThat(game.participants()).hasSize(2);

        verify(lobbyGateway).markGameStarted("l-1");
        verify(gameRepository).save(game);
    }
}
