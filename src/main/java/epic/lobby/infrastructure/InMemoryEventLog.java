package epic.lobby.infrastructure;

import epic.lobby.domain.EventLog;
import epic.lobby.domain.GameId;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryEventLog implements EventLog {
    private final Map<GameId, List<String>> messagesByGame = new ConcurrentHashMap<>();

    @Override
    public void logEvent(GameId gameId, String message) {
        messagesByGame.computeIfAbsent(gameId, id -> new CopyOnWriteArrayList<>()).add(message);
    }

    public List<String> messagesOf(GameId gameId) {
        return List.copyOf(messagesByGame.getOrDefault(gameId, List.of()));
    }
}
