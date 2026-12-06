package epic.domain.player.identity;

public record PlayerName(String value) {

    public PlayerName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
