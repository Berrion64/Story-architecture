package epic.game.domain;

import java.util.Objects;

public record GameParticipant(
        String heroId,
        String name,
        String playerId,
        int level,
        HitPoints hitPoints
) {

    public GameParticipant {
        if (heroId == null || heroId.isBlank()) {
            throw new IllegalArgumentException(
                    "Hero id cannot be empty"
            );
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Hero name cannot be empty"
            );
        }

        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Player id cannot be empty"
            );
        }

        if (level < 1) {
            throw new IllegalArgumentException(
                    "Hero level must be positive"
            );
        }

        Objects.requireNonNull(hitPoints);
    }

    public boolean isEliminated() {
        return hitPoints.isEliminated();
    }

    public GameParticipant takeDamage(int damage) {
        return new GameParticipant(
                heroId,
                name,
                playerId,
                level,
                hitPoints.takeDamage(damage)
        );
    }

    public GameParticipant restoreHitPoints() {
        return new GameParticipant(
                heroId,
                name,
                playerId,
                level,
                hitPoints.restore()
        );
    }
}
