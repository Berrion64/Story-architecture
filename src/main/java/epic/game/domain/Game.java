package epic.game.domain;

import java.util.List;
import java.util.Objects;

public class Game {

    private final GameId id;
    private final String lobbyId;
    private final GameMode mode;
    private final List<GameParticipant> participants;

    private GameState state;
    private String winnerHeroId;

    public Game(
            GameId id,
            String lobbyId,
            List<GameParticipant> participants
    ) {
        this.id = Objects.requireNonNull(id);

        if (lobbyId == null || lobbyId.isBlank()) {
            throw new IllegalArgumentException(
                    "Lobby id cannot be empty"
            );
        }

        Objects.requireNonNull(participants);

        if (participants.isEmpty() || participants.size() > 4) {
            throw new IllegalArgumentException(
                    "Invalid number of participants"
            );
        }

        validateUniqueParticipants(participants);

        this.lobbyId = lobbyId;
        this.mode = GameMode.FREE_FOR_ALL;
        this.state = GameState.IN_PROGRESS;
        this.winnerHeroId = null;

        this.participants = participants.stream()
                .map(GameParticipant::restoreHitPoints)
                .toList();
    }

    private void validateUniqueParticipants(
            List<GameParticipant> participants
    ) {
        long uniqueHeroes = participants.stream()
                .map(GameParticipant::heroId)
                .distinct()
                .count();

        long uniquePlayers = participants.stream()
                .map(GameParticipant::playerId)
                .distinct()
                .count();

        if (uniqueHeroes != participants.size()) {
            throw new IllegalArgumentException(
                    "Duplicate heroes are not allowed"
            );
        }

        if (uniquePlayers != participants.size()) {
            throw new IllegalArgumentException(
                    "Each player must have only one hero"
            );
        }
    }

    public GameId id() {
        return id;
    }

    public String lobbyId() {
        return lobbyId;
    }

    public GameMode mode() {
        return mode;
    }

    public GameState state() {
        return state;
    }

    public String winnerHeroId() {
        return winnerHeroId;
    }

    public List<GameParticipant> participants() {
        return participants;
    }

    public boolean containsPlayer(String playerId) {
        return participants.stream()
                .anyMatch(participant ->
                        participant.playerId().equals(playerId));
    }

    public boolean containsHero(String heroId) {
        return participants.stream()
                .anyMatch(participant ->
                        participant.heroId().equals(heroId));
    }

    public boolean isFinished() {
        return state == GameState.FINISHED;
    }
}