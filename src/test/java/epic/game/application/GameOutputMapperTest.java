package epic.game.application;

import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameOutputMapperTest {

    private GameOutputMapper mapper;
    private Game game;

    @BeforeEach
    void setUp() {
        mapper = new GameOutputMapper();

        GameParticipant firstParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        GameParticipant secondParticipant = new GameParticipant(
                "h-2",
                "Eldrin",
                "p-2",
                1,
                HitPoints.full(10)
        );

        game = new Game(
                new GameId("g-1"),
                "l-1",
                List.of(firstParticipant, secondParticipant)
        );
    }

    @Test
    void givenGame_whenMapping_thenReturnsGameId() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.id()).isEqualTo("g-1");
    }

    @Test
    void givenGame_whenMapping_thenReturnsLobbyId() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.lobbyId()).isEqualTo("l-1");
    }

    @Test
    void givenGame_whenMapping_thenReturnsFreeForAllMode() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.mode()).isEqualTo("FREE_FOR_ALL");
    }

    @Test
    void givenNewGame_whenMapping_thenReturnsInProgressState() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.state()).isEqualTo("IN_PROGRESS");
    }

    @Test
    void givenNewGame_whenMapping_thenReturnsNullWinner() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.winnerHeroId()).isNull();
    }

    @Test
    void givenTwoParticipants_whenMapping_thenReturnsTwoHeroes() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.heroes()).hasSize(2);
    }

    @Test
    void givenFirstParticipant_whenMapping_thenReturnsHeroProperties() {
        GameOutput output = mapper.toOutput(game);

        GameParticipantOutput hero = output.heroes().get(0);

        assertThat(hero.id()).isEqualTo("h-1");
        assertThat(hero.name()).isEqualTo("Thorin");
        assertThat(hero.playerId()).isEqualTo("p-1");
        assertThat(hero.level()).isEqualTo(2);
    }

    @Test
    void givenSecondParticipant_whenMapping_thenReturnsHeroProperties() {
        GameOutput output = mapper.toOutput(game);

        GameParticipantOutput hero = output.heroes().get(1);

        assertThat(hero.id()).isEqualTo("h-2");
        assertThat(hero.name()).isEqualTo("Eldrin");
        assertThat(hero.playerId()).isEqualTo("p-2");
        assertThat(hero.level()).isEqualTo(1);
    }

    @Test
    void givenParticipants_whenMapping_thenReturnsHitPoints() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.heroes().get(0).hitPoints())
                .isEqualTo(new HitPointsOutput(24, 24));

        assertThat(output.heroes().get(1).hitPoints())
                .isEqualTo(new HitPointsOutput(10, 10));
    }

    @Test
    void givenParticipants_whenMapping_thenPreservesOrder() {
        GameOutput output = mapper.toOutput(game);

        assertThat(output.heroes())
                .containsExactly(
                        new GameParticipantOutput(
                                "h-1",
                                "Thorin",
                                "p-1",
                                2,
                                new HitPointsOutput(24, 24)
                        ),
                        new GameParticipantOutput(
                                "h-2",
                                "Eldrin",
                                "p-2",
                                1,
                                new HitPointsOutput(10, 10)
                        )
                )
                .inOrder();
    }

    @Test
    void givenGameOutput_whenModifyingHeroes_thenThrowsException() {
        GameOutput output = mapper.toOutput(game);

        assertThrows(
                UnsupportedOperationException.class,
                () -> output.heroes().clear()
        );
    }
}
