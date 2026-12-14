package epic.hero.infrastructure;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static org.junit.jupiter.api.Assertions.assertThrows;

import epic.hero.application.NotAuthenticatedException;
import epic.hero.domain.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class InMemoryAuthenticationTest {
    private static final String TOKEN = "jeton-aria";
    private static final String OTHER_TOKEN = "jeton-bram";

    private final InMemoryAuthentication authentication = new InMemoryAuthentication();

    @BeforeEach
    void registerPlayers() {
        authentication.register(TOKEN, aPlayerId());
        authentication.register(OTHER_TOKEN, anotherPlayerId());
    }

    @Test
    void identify_validToken_returnsThePlayerId() {
        PlayerId playerId = authentication.identify("Bearer " + TOKEN);

        assertThat(playerId).isEqualTo(aPlayerId());
    }

    @Test
    void identify_tokenOfAnotherPlayer_returnsThatPlayerId() {
        PlayerId playerId = authentication.identify("Bearer " + OTHER_TOKEN);

        assertThat(playerId).isEqualTo(anotherPlayerId());
    }

    @Test
    void identify_unknownToken_isRefused() {
        assertThrows(NotAuthenticatedException.class, () -> authentication.identify("Bearer unknown-token"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"jeton-aria", "Basic jeton-aria", "Bearer", "Bearer ", "Bearer    "})
    void identify_headerWithoutAValidBearerToken_isRefused(String header) {
        assertThrows(NotAuthenticatedException.class, () -> authentication.identify(header));
    }
}
