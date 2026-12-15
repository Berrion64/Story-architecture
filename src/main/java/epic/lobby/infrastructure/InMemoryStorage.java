package epic.lobby.infrastructure;

public record InMemoryStorage(InMemoryLobbyRepository lobbies, InMemoryHeroCatalog heroes,
                              InMemoryPlayerDirectory players, InMemoryActiveGames activeGames,
                              InMemoryAuthentication authentication) {

    public static InMemoryStorage empty() {
        return new InMemoryStorage(new InMemoryLobbyRepository(), new InMemoryHeroCatalog(),
                new InMemoryPlayerDirectory(), new InMemoryActiveGames(), new InMemoryAuthentication());
    }
}
