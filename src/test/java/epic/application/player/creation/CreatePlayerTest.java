package epic.application.player.creation;

import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreatePlayerTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[CreatePlayerTest] 1. Création du joueur 'Arthur' via CreatePlayer");
        var repo = new InMemoryPlayerRepository();
        var player = new CreatePlayer(repo).execute("Arthur");

        System.out.println("[CreatePlayerTest] 2. Vérification de la persistance dans InMemoryPlayerRepository");
        assertEquals(player, repo.findById(player.getId()).orElseThrow());
        System.out.println("[CreatePlayerTest]    -> OK: joueur retrouvé par ID = " + player.getId() + ", nom = " + player.getName());
    }
}
