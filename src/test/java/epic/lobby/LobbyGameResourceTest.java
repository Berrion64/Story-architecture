package epic.lobby;

import epic.lobby.domain.GameId;
import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.InMemoryStorage;
import epic.lobby.installer.LobbyInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LobbyGameResourceTest extends JerseyTest {
    private InMemoryStorage storage;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        storage = DemoData.seed(InMemoryStorage.empty());
        return new LobbyInstaller(storage).install(new ResourceConfig());
    }

    private Response lancer(String lobbyId, String token) {
        var requete = target("/lobbies/" + lobbyId + "/game").request();
        if (token != null) {
            requete = requete.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return requete.post(Entity.text(""));
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = reponse.readEntity(Map.class);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void lHoteLanceLaPartie_201AvecLocationEtLeGroupe() {
        Response reponse = lancer("l-12", "jeton-aria");

        assertEquals(201, reponse.getStatus());
        Map<?, ?> partie = reponse.readEntity(Map.class);
        assertTrue(reponse.getLocation().getPath().endsWith("/games/" + partie.get("id")));
        assertEquals("l-12", partie.get("lobbyId"));
        assertEquals(List.of(
                Map.of("id", "h-3", "name", "Thorin", "playerId", "p-7f3a"),
                Map.of("id", "h-8", "name", "Eldrin", "playerId", "p-91bc")), partie.get("heroes"));
    }

    @Test void leDebutDeLaPartieEstJournalise() {
        Map<?, ?> partie = lancer("l-12", "jeton-aria").readEntity(Map.class);

        assertEquals(List.of("La partie commence avec Thorin, Eldrin."),
                storage.eventLog().messagesOf(new GameId((String) partie.get("id"))));
    }

    @Test void sansJeton_401() {
        assertErreur(lancer("l-12", null), 401, "NOT_AUTHENTICATED");
    }

    @Test void unMembreQuiNEstPasLHote_403() {
        assertErreur(lancer("l-12", "jeton-bram"), 403, "NOT_HOST");
    }

    @Test void lobbyInexistant_404() {
        assertErreur(lancer("l-999", "jeton-aria"), 404, "LOBBY_NOT_FOUND");
    }

    @Test void unMembreSansHeros_409() {
        assertErreur(lancer("l-15", "jeton-cara"), 409, "PLAYERS_NOT_READY");
    }

    @Test void relancerUnePartie_409() {
        lancer("l-12", "jeton-aria");

        assertErreur(lancer("l-12", "jeton-aria"), 409, "GAME_ALREADY_STARTED");
    }

    @Test void uneRouteInconnueResteUn404_etPasUn500() {
        assertEquals(404, target("/inconnue").request().get().getStatus());
    }
}
