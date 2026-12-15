package epic.lobby.application;

import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.HeroCatalog;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.LobbyRepository;

public class SelectHeroUseCase {
    private final LobbyRepository lobbies;
    private final HeroCatalog heroes;
    private final ActiveGames activeGames;
    private final LobbyOutputAssembler assembler;

    public SelectHeroUseCase(LobbyRepository lobbies, HeroCatalog heroes, ActiveGames activeGames,
                             LobbyOutputAssembler assembler) {
        this.lobbies = lobbies;
        this.heroes = heroes;
        this.activeGames = activeGames;
        this.assembler = assembler;
    }

    public LobbyOutput execute(SelectHeroCommand command) {
        synchronized (lobbies) {
            Lobby lobby = lobbies.get(command.lobbyId());

            requireActingForSelf(command);

            LobbyHero hero = heroes.get(command.heroId());

            lobby.selectHero(
                    command.player(),
                    hero,
                    activeGames
            );

            lobbies.save(lobby);

            return assembler.from(lobby);
        }
    }

    private static void requireActingForSelf(SelectHeroCommand command) {
        if (!command.caller().equals(command.player())) {
            throw new ActingForAnotherPlayerException();
        }
    }
}
