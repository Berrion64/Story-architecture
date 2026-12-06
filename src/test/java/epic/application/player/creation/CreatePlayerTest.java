package epic.application.player.creation;

import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreatePlayerTest {
 @Test void verifiesBehavior() { var repo = new InMemoryPlayerRepository(); var player = new CreatePlayer(repo).execute("Arthur"); assertEquals(player, repo.findById(player.getId()).orElseThrow()); }
}
