package epic.application.hero.item;

import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public record UseItemCommand(PlayerId caller, String heroId, String equipmentId) {

    public UseItemCommand {
        Objects.requireNonNull(caller);
    }
}
