package epic.game.infrastructure;

import epic.application.hero.item.GameParticipation;
import epic.domain.hero.identity.HeroId;

import java.util.Objects;

public final class GameParticipationAdapter implements GameParticipation {

    private final InMemoryGameRepository games;

    public GameParticipationAdapter(InMemoryGameRepository games) {
        this.games = Objects.requireNonNull(games);
    }

    @Override
    public boolean isEliminatedFromGameInProgress(HeroId hero) {
        return games.isHeroEliminatedInActiveGame(hero.toString());
    }
}
