package epic.application.hero.inventory;

import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public record AddItemCommand(PlayerId caller, String heroId, String equipmentId) {

    public AddItemCommand {
        Objects.requireNonNull(caller);
    }
}
