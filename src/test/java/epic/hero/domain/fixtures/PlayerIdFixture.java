package epic.hero.domain.fixtures;

import epic.hero.domain.PlayerId;

public final class PlayerIdFixture {
    public static final String PLAYER_ID = "p-7f3a";
    public static final String OTHER_PLAYER_ID = "p-91bc";

    private PlayerIdFixture() {}

    public static PlayerId aPlayerId() {
        return new PlayerId(PLAYER_ID);
    }

    public static PlayerId anotherPlayerId() {
        return new PlayerId(OTHER_PLAYER_ID);
    }
}
