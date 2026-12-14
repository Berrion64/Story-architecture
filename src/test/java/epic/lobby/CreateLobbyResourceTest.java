package epic.lobby;

import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.InMemoryStorage;
import epic.lobby.installer.LobbyInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateLobbyResourceTest extends JerseyTest {
    private static final String TOKEN_ARIA = "Bearer jeton-aria";
    private static final String TOKEN_CARA = "Bearer jeton-cara";
    private InMemoryStorage storage;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        storage = DemoData.seed(InMemoryStorage.empty());
        return new LobbyInstaller(storage).install(new ResourceConfig());
    }

    private Invocation.Builder requete(String chemin, String token) {
        var requete = target(chemin).request(MediaType.APPLICATION_JSON);
        return token == null ? requete : requete.header(HttpHeaders.AUTHORIZATION, token);
    }

    private Response creer(String token) {
        return requete("/lobbies", token).post(null);
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = reponse.readEntity(Map.class);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void creerUnLobby_201AvecLocationEtLeCreateurCommeHote() {
        Response reponse = creer(TOKEN_CARA);

        assertEquals(201, reponse.getStatus());
        Map<?, ?> lobby = reponse.readEntity(Map.class);
        assertTrue(reponse.getLocation().getPath().endsWith("/lobbies/" + lobby.get("id")));
        assertEquals("OPEN", lobby.get("state"));
        assertEquals("p-c204", lobby.get("hostId"));
        assertEquals(3, ((Number) lobby.get("availableSeats")).intValue());
        List<?> joueurs = (List<?>) lobby.get("players");
        assertEquals(1, joueurs.size());
        Map<?, ?> hote = (Map<?, ?>) joueurs.get(0);
        assertEquals("p-c204", hote.get("playerId"));
        assertEquals("Cara", hote.get("pseudonym"));
        assertNull(hote.get("hero"));
    }

    @Test void creerUnLobbyAvecUnCorpsJsonEstAccepteEtIgnore() {
        assertEquals(201, requete("/lobbies", TOKEN_CARA).post(Entity.json(Map.of())).getStatus());
    }

    @Test void creerUnLobbyQuandOnEstDejaDansUnLobbyOuvert_409() {
        assertErreur(creer(TOKEN_ARIA), 409, "ALREADY_IN_LOBBY");
    }

    @Test void creerUnLobbySansJeton_401() {
        assertErreur(creer(null), 401, "NOT_AUTHENTICATED");
        assertErreur(creer("Bearer inconnu"), 401, "NOT_AUTHENTICATED");
    }

    @Test void leCourrielNApparaitJamais() {
        assertEquals(-1, creer(TOKEN_CARA).readEntity(String.class).indexOf("email"));
    }
}
