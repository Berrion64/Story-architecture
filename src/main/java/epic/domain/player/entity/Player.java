package epic.domain.player.entity;

import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.PlayerName;

import java.util.Objects;

public final class Player {

    private final PlayerId id;
    private final PlayerName name;

    public Player(PlayerId id, PlayerName name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    public PlayerId getId() {
        return id;
    }

    public PlayerName getName() {
        return name;
    }

    @Override
    public boolean equals(Object object) {
        return this == object || (object instanceof Player other && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
