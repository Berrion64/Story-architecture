package epic.game.application;

import epic.game.application.port.HeroGateway;
import epic.game.application.port.LobbyGateway;
import epic.game.application.port.LobbyMemberSnapshot;
import epic.game.application.port.LobbySnapshot;
import epic.game.domain.Game;
import epic.game.domain.GameAlreadyStartedException;
import epic.game.domain.GameIdGenerator;
import epic.game.domain.GameParticipant;
import epic.game.domain.GameRepository;
import epic.game.domain.LobbyNotFoundException;
import epic.game.domain.NotHostException;
import epic.game.domain.PlayersNotReadyException;
import epic.game.domain.NotEnoughPlayersException;
import java.util.List;

public class StartGameUseCase {

    private final GameRepository gameRepository;
    private final LobbyGateway lobbyGateway;
    private final HeroGateway heroGateway;
    private final GameIdGenerator gameIdGenerator;

    public StartGameUseCase(
            GameRepository gameRepository,
            LobbyGateway lobbyGateway,
            HeroGateway heroGateway,
            GameIdGenerator gameIdGenerator
    ) {
        this.gameRepository = gameRepository;
        this.lobbyGateway = lobbyGateway;
        this.heroGateway = heroGateway;
        this.gameIdGenerator = gameIdGenerator;
    }

    private void validateEnoughPlayers(LobbySnapshot lobby) {
        if (lobby.playerCount() < 2) {
            throw new NotEnoughPlayersException();
        }
    }

    public Game execute(StartGameCommand command) {
        LobbySnapshot lobby = findLobby(command.lobbyId());

        validateHost(lobby, command.playerId());
        validateGameNotStarted(lobby);
        validateEnoughPlayers(lobby);
        validatePlayersReady(lobby);

        List<GameParticipant> participants = lobby.members()
                .stream()
                .map(this::findParticipant)
                .toList();

        Game game = new Game(
                gameIdGenerator.generate(),
                lobby.id(),
                participants
        );

        lobbyGateway.markGameStarted(lobby.id());
        gameRepository.save(game);

        return game;
    }
    private LobbySnapshot findLobby(String lobbyId) {
        return lobbyGateway.findById(lobbyId)
                .orElseThrow(
                        () -> new LobbyNotFoundException(lobbyId)
                );
    }

    private void validateHost(
            LobbySnapshot lobby,
            String playerId
    ) {
        if (!lobby.isHostedBy(playerId)) {
            throw new NotHostException();
        }
    }

    private void validateGameNotStarted(LobbySnapshot lobby) {
        if (lobby.gameStarted()
                || gameRepository.findByLobbyId(lobby.id()).isPresent()) {
            throw new GameAlreadyStartedException(lobby.id());
        }
    }

    private void validatePlayersReady(LobbySnapshot lobby) {
        if (!lobby.areAllPlayersReady()) {
            throw new PlayersNotReadyException();
        }
    }

    private GameParticipant findParticipant(
            LobbyMemberSnapshot member
    ) {
        return heroGateway.findById(member.selectedHeroId())
                .filter(hero -> hero.heroId()
                        .equals(member.selectedHeroId()))
                .filter(hero -> hero.playerId()
                        .equals(member.playerId()))
                .orElseThrow(PlayersNotReadyException::new);
    }
}
