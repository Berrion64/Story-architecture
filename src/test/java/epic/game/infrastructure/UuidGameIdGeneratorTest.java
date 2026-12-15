package epic.game.infrastructure;

import epic.game.domain.GameId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.google.common.truth.Truth.assertThat;

class UuidGameIdGeneratorTest {

    private UuidGameIdGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new UuidGameIdGenerator();
    }

    @Test
    void whenGeneratingGameId_thenContainsExpectedPrefix() {
        GameId id = generator.generate();

        assertThat(id.value()).startsWith("g-");
    }

    @Test
    void whenGeneratingTwoGameIds_thenReturnsDifferentIds() {
        GameId firstId = generator.generate();
        GameId secondId = generator.generate();

        assertThat(firstId).isNotEqualTo(secondId);
    }

    @Test
    void whenGeneratingGameId_thenContainsValidUuid() {
        GameId id = generator.generate();

        String uuidValue = id.value().substring(2);

        UUID uuid = UUID.fromString(uuidValue);

        assertThat(uuid.toString()).isEqualTo(uuidValue);
    }
}