package epic.game.infrastructure;

import epic.domain.hero.identity.HeroId;
import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class GameParticipationAdapterTest {

    private final HeroId first = HeroId.generate();
    private final HeroId second = HeroId.generate();
    private final HeroId third = HeroId.generate();
    private InMemoryGameRepository games;
    private GameParticipationAdapter adapter;

    @BeforeEach
    void setUp() {
        games = new InMemoryGameRepository();
        adapter = new GameParticipationAdapter(games);
    }

    private static GameParticipant participant(HeroId hero, String player) {
        return new GameParticipant(hero.toString(), "Heros " + player, player, 1, HitPoints.full(10));
    }

    private Game game(HeroId... heroes) {
        List<GameParticipant> participants = new java.util.ArrayList<>();
        for (int index = 0; index < heroes.length; index++) {
            participants.add(participant(heroes[index], "p-" + index));
        }
        Game game = new Game(new GameId("g-1"), "l-1", participants);
        games.save(game);
        return game;
    }

    @Test
    void givenHeroEliminatedInGameInProgress_whenChecking_thenEliminated() {
        game(first, second, third).applyDamage(first.toString(), 10);

        assertThat(adapter.isEliminatedFromGameInProgress(first)).isTrue();
        assertThat(adapter.isEliminatedFromGameInProgress(second)).isFalse();
    }

    @Test
    void givenGameFinished_whenChecking_thenNoLongerEliminated() {
        game(first, second).applyDamage(first.toString(), 10);

        assertThat(adapter.isEliminatedFromGameInProgress(first)).isFalse();
    }

    @Test
    void givenHeroOutsideAnyGame_whenChecking_thenNotEliminated() {
        game(second, third);

        assertThat(adapter.isEliminatedFromGameInProgress(first)).isFalse();
    }
}
