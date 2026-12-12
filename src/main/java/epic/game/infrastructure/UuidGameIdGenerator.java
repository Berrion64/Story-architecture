package epic.game.infrastructure;

import epic.game.domain.GameId;
import epic.game.domain.GameIdGenerator;

import java.util.UUID;

public class UuidGameIdGenerator implements GameIdGenerator {

    @Override
    public GameId generate() {
        return new GameId("g-" + UUID.randomUUID());
    }
}
