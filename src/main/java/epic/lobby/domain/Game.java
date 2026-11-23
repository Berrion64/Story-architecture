package epic.lobby.domain;

import java.util.List;

public class Game {
    private final GameId id;
    private final LobbyId lobbyId;
    private final List<LobbyHero> heroes;

    private Game(GameId id, LobbyId lobbyId, List<LobbyHero> heroes) {
        this.id = id;
        this.lobbyId = lobbyId;
        this.heroes = List.copyOf(heroes);
    }

    public static Game launch(GameId id, LobbyId lobbyId, List<LobbyHero> heroes) {
        if (id == null || lobbyId == null) {
            throw new InvalidGameException("une partie a toujours un identifiant et un lobby d'origine");
        }
        if (heroes == null || heroes.isEmpty() || heroes.size() > Lobby.MAX_PLAYERS) {
            throw new InvalidGameException("une partie se lance de 1 à " + Lobby.MAX_PLAYERS + " héros");
        }
        return new Game(id, lobbyId, heroes);
    }

    public GameId id() { return id; }

    public LobbyId lobbyId() { return lobbyId; }

    public List<LobbyHero> heroes() { return heroes; }

    public String heroNames() {
        return String.join(", ", heroes.stream().map(LobbyHero::name).toList());
    }
}
