package epic.lobby.infrastructure;

import epic.lobby.domain.HeroId;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;

import java.util.List;

public final class DemoData {
    private static final PlayerId ARIA = new PlayerId("p-7f3a");
    private static final PlayerId BRAM = new PlayerId("p-91bc");
    private static final PlayerId CARA = new PlayerId("p-c204");

    private DemoData() {}

    public static InMemoryStorage seed(InMemoryStorage storage) {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.players().register(CARA, "Cara");
        storage.authentication().register("jeton-aria", ARIA);
        storage.authentication().register("jeton-bram", BRAM);
        storage.authentication().register("jeton-cara", CARA);
        storage.heroes().add(new LobbyHero(new HeroId("h-3"), "Thorin", ARIA));
        storage.heroes().add(new LobbyHero(new HeroId("h-4"), "Lyra", ARIA));
        storage.heroes().add(new LobbyHero(new HeroId("h-8"), "Eldrin", BRAM));
        storage.heroes().add(new LobbyHero(new HeroId("h-9"), "Garrok", BRAM));
        storage.activeGames().engage(new HeroId("h-9"));
        storage.lobbies().save(new Lobby(new LobbyId("l-12"),
                List.of(Member.withoutHero(ARIA), Member.withoutHero(BRAM)), LobbyState.OPEN));
        return storage;
    }
}
