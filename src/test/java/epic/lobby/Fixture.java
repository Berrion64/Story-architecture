package epic.lobby;

import epic.lobby.domain.HeroId;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;

import java.util.List;

final class Fixture {
    static final PlayerId ARIA = new PlayerId("p-7f3a");
    static final PlayerId BRAM = new PlayerId("p-91bc");
    static final PlayerId CARA = new PlayerId("p-c204");
    static final LobbyId LOBBY = new LobbyId("l-12");
    static final LobbyHero THORIN = new LobbyHero(new HeroId("h-3"), "Thorin", ARIA);
    static final LobbyHero LYRA = new LobbyHero(new HeroId("h-4"), "Lyra", ARIA);
    static final LobbyHero ELDRIN = new LobbyHero(new HeroId("h-8"), "Eldrin", BRAM);
    static final LobbyHero GARROK = new LobbyHero(new HeroId("h-9"), "Garrok", BRAM);

    private Fixture() {}

    static Lobby lobbyOf(LobbyState state, PlayerId... players) {
        return new Lobby(LOBBY, List.of(players).stream().map(Member::withoutHero).toList(), state);
    }
}
