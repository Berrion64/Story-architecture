package epic.game.api;

import epic.config.ApplicationContext;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FreeForAllIntegrationTest extends JerseyTest {

    private record Player(String id, String token, String heroId) {}

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        return ApplicationContext.createResourceConfig();
    }

    private Player createPlayer(String name) {
        String email = name.toLowerCase() + "@example.com";
        String password = "TestPassword123!";

        try (Response response = target("players").request()
                .post(Entity.json(Map.of(
                        "pseudonym", name,
                        "email", email,
                        "password", password
                )))) {
            assertEquals(201, response.getStatus());
        }

        String playerId;
        String token;

        try (Response response = target("sessions").request()
                .post(Entity.json(Map.of(
                        "email", email,
                        "password", password
                )))) {
            assertEquals(201, response.getStatus());

            Map<?, ?> session = response.readEntity(Map.class);
            playerId = session.get("playerId").toString();
            token = session.get("token").toString();
        }

        try (Response response = target("players/" + playerId + "/heroes")
                .request()
                .header("Authorization", "Bearer " + token)
                .post(Entity.json(Map.of(
                        "name", name + "Hero",
                        "species", "HUMAN",
                        "heroClass", "WARRIOR",
                        "strength", 14,
                        "dexterity", 14,
                        "constitution", 14,
                        "intelligence", 10,
                        "wisdom", 10,
                        "charisma", 10
                )))) {
            assertEquals(201, response.getStatus());

            Map<?, ?> hero = response.readEntity(Map.class);

            return new Player(
                    playerId,
                    token,
                    hero.get("id").toString()
            );
        }
    }

    private String createLobby(Player host) {
        try (Response response = target("lobbies").request()
                .header("Authorization", "Bearer " + host.token())
                .post(Entity.text(""))) {
            assertEquals(201, response.getStatus());

            return response.readEntity(Map.class)
                    .get("id").toString();
        }
    }

    private void joinLobby(String lobbyId, Player player) {
        try (Response response = target("lobbies/" + lobbyId + "/players")
                .request()
                .header("Authorization", "Bearer " + player.token())
                .post(Entity.text(""))) {
            assertEquals(201, response.getStatus());
        }
    }

    private void selectHero(String lobbyId, Player player) {
        try (Response response = target(
                "lobbies/" + lobbyId + "/players/"
                        + player.id() + "/hero"
        ).request()
                .header("Authorization", "Bearer " + player.token())
                .put(Entity.json(Map.of(
                        "heroId", player.heroId()
                )))) {
            assertEquals(200, response.getStatus());
        }
    }

    private String prepareLobby(Player host, Player guest) {
        String lobbyId = createLobby(host);

        joinLobby(lobbyId, guest);
        selectHero(lobbyId, host);
        selectHero(lobbyId, guest);

        return lobbyId;
    }

    private Response startGame(
            String lobbyId,
            String token,
            String mode
    ) {
        var route = target("lobbies/" + lobbyId + "/game");

        if (mode != null) {
            route = route.queryParam("mode", mode);
        }

        var request = route.request();

        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }

        return request.post(Entity.text(""));
    }

    @Test
    void startFreeForAll_201() {
        Player host = createPlayer("Alice");
        Player guest = createPlayer("Bruno");

        String lobbyId = prepareLobby(host, guest);

        try (Response response = startGame(
                lobbyId, host.token(), "FREE_FOR_ALL"
        )) {
            assertEquals(201, response.getStatus());
            assertNotNull(response.getLocation());

            Map<?, ?> game = response.readEntity(Map.class);

            assertEquals("FREE_FOR_ALL", game.get("mode"));
            assertEquals("IN_PROGRESS", game.get("state"));
            assertEquals(lobbyId, game.get("lobbyId"));

            List<?> heroes = (List<?>) game.get("heroes");

            assertEquals(2, heroes.size());

            for (Object element : heroes) {
                Map<?, ?> hero = (Map<?, ?>) element;
                Map<?, ?> hitPoints = (Map<?, ?>) hero.get("hitPoints");

                assertEquals(
                        hitPoints.get("max"),
                        hitPoints.get("current")
                );
            }
        }
    }

    @Test
    void startWithoutAuthentication_401() {
        try (Response response = startGame(
                "unknown", null, "FREE_FOR_ALL"
        )) {
            assertEquals(401, response.getStatus());
        }
    }

    @Test
    void startByGuest_403() {
        Player host = createPlayer("Alice");
        Player guest = createPlayer("Bruno");

        String lobbyId = prepareLobby(host, guest);

        try (Response response = startGame(
                lobbyId, guest.token(), "FREE_FOR_ALL"
        )) {
            assertEquals(403, response.getStatus());
        }
    }

    @Test
    void startTwice_409() {
        Player host = createPlayer("Alice");
        Player guest = createPlayer("Bruno");

        String lobbyId = prepareLobby(host, guest);

        try (Response response = startGame(
                lobbyId, host.token(), "FREE_FOR_ALL"
        )) {
            assertEquals(201, response.getStatus());
        }

        try (Response response = startGame(
                lobbyId, host.token(), "FREE_FOR_ALL"
        )) {
            assertEquals(409, response.getStatus());
        }
    }

    @Test
    void cooperativeModeStillWorks_201() {
        Player host = createPlayer("Alice");
        Player guest = createPlayer("Bruno");

        String lobbyId = prepareLobby(host, guest);

        try (Response response = startGame(
                lobbyId, host.token(), null
        )) {
            assertEquals(201, response.getStatus());

            Map<?, ?> game = response.readEntity(Map.class);

            String gameId = game.get("id").toString();

            try (Response consultation = target("games/" + gameId)
                    .request()
                    .header("Authorization", "Bearer " + host.token())
                    .get()) {
                assertEquals(200, consultation.getStatus());

                Map<?, ?> result = consultation.readEntity(Map.class);

                assertEquals("COOPERATIVE", result.get("mode"));
            }
        }
    }
}