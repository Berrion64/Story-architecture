package epic.lobby.infrastructure;

public record InMemoryStorage(InMemoryLobbyRepository lobbies, InMemoryGameRepository games,
                              InMemoryEventLog eventLog, InMemoryAuthentication authentication) {

    public static InMemoryStorage empty() {
        return new InMemoryStorage(new InMemoryLobbyRepository(), new InMemoryGameRepository(),
                new InMemoryEventLog(), new InMemoryAuthentication());
    }
}
