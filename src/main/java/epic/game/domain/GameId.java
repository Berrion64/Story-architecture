package epic.game.domain;

public record GameId(String value) {

    public GameId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Game id cannot be empty");
        }
    }
}
