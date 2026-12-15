package epic.lobby;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.InMemoryStorage;
import epic.lobby.installer.LobbyInstaller;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class JoinLobbyResourceTest extends JerseyTest {

    private static final String TOKEN_ARIA = "Bearer jeton-aria";
    private static final String TOKEN_CARA = "Bearer jeton-cara";

    private InMemoryStorage storage;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        storage = DemoData.seed(InMemoryStorage.empty());

        return new LobbyInstaller(storage)
                .install(new ResourceConfig());
    }

    private Response rejoindre(String lobbyId, String token) {
        var requete = target("/lobbies/" + lobbyId + "/players")
                .request(MediaType.APPLICATION_JSON);

        if (token != null) {
            requete.header(HttpHeaders.AUTHORIZATION, token);
        }

        return requete.post(null);
    }

    private static void assertErreur(
            Response reponse,
            int statut,
            String code
    ) {
        assertEquals(statut, reponse.getStatus());

        Map<?, ?> erreur = reponse.readEntity(Map.class);

        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test
    void rejoindreUnLobby_201() {
        Response reponse = rejoindre("l-12", TOKEN_CARA);

        assertEquals(201, reponse.getStatus());

        assertTrue(reponse.getLocation().getPath()
                .endsWith("/lobbies/l-12/players/p-c204"));

        Map<?, ?> lobby = reponse.readEntity(Map.class);

        assertEquals("l-12", lobby.get("id"));
        assertEquals("OPEN", lobby.get("state"));
        assertEquals("p-7f3a", lobby.get("hostId"));

        List<?> joueurs = (List<?>) lobby.get("players");

        assertEquals(3, joueurs.size());

        Map<?, ?> membre = (Map<?, ?>) joueurs.get(2);

        assertEquals("p-c204", membre.get("playerId"));
        assertEquals("Cara", membre.get("pseudonym"));
        assertNull(membre.get("hero"));

        assertEquals(1,
                ((Number) lobby.get("availableSeats")).intValue());
    }

    @Test
    void adhesionEstConservee() {
        assertEquals(201,
                rejoindre("l-12", TOKEN_CARA).getStatus());

        assertTrue(storage.lobbies()
                .get(LOBBY)
                .containsMember(CARA));
    }

    @Test
    void sansJeton_401() {
        assertErreur(
                rejoindre("l-12", null),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void jetonInvalide_401() {
        assertErreur(
                rejoindre("l-12", "Bearer inconnu"),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void lobbyInexistant_404() {
        assertErreur(
                rejoindre("l-inconnu", TOKEN_CARA),
                404,
                "LOBBY_NOT_FOUND"
        );
    }

    @Test
    void dejaMembre_409() {
        assertErreur(
                rejoindre("l-12", TOKEN_ARIA),
                409,
                "ALREADY_MEMBER"
        );
    }

    @Test
    void dejaDansUnAutreLobby_409() {
        storage.lobbies().save(
                Lobby.open(new LobbyId("l-autre"), CARA)
        );

        assertErreur(
                rejoindre("l-12", TOKEN_CARA),
                409,
                "ALREADY_IN_LOBBY"
        );
    }

    @Test
    void lobbyPlein_409() {
        storage.lobbies().save(
                lobbyOf(
                        LobbyState.OPEN,
                        ARIA,
                        BRAM,
                        new PlayerId("p-4"),
                        new PlayerId("p-5")
                )
        );

        assertErreur(
                rejoindre("l-12", TOKEN_CARA),
                409,
                "LOBBY_FULL"
        );
    }

    @Test
    void partieDejaLancee_409() {
        storage.lobbies().save(
                lobbyOf(LobbyState.STARTED, ARIA, BRAM)
        );

        assertErreur(
                rejoindre("l-12", TOKEN_CARA),
                409,
                "GAME_ALREADY_STARTED"
        );
    }

    @Test
    void aucunCourrielDansLaReponse() {
        Response reponse = rejoindre("l-12", TOKEN_CARA);

        assertEquals(201, reponse.getStatus());

        assertFalse(
                reponse.readEntity(String.class).contains("email")
        );
    }
}