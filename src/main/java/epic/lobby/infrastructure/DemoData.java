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
        storage.authentication().register("jeton-aria", ARIA);
        storage.authentication().register("jeton-bram", BRAM);
        storage.authentication().register("jeton-cara", CARA);
        storage.lobbies().save(new Lobby(new LobbyId("l-12"), List.of(
                Member.withHero(ARIA, new LobbyHero(new HeroId("h-3"), "Thorin", ARIA)),
                Member.withHero(BRAM, new LobbyHero(new HeroId("h-8"), "Eldrin", BRAM))), LobbyState.OPEN));
        storage.lobbies().save(new Lobby(new LobbyId("l-15"), List.of(Member.withoutHero(CARA)), LobbyState.OPEN));
        return storage;
    }
}
