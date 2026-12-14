package epic.lobby;

import epic.lobby.domain.HeroId;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.InMemoryStorage;
import epic.lobby.installer.LobbyInstaller;
import jakarta.ws.rs.client.Entity;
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

import static epic.lobby.Fixture.ARIA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LobbyResourceTest extends JerseyTest {
    private static final String TOKEN_ARIA = "Bearer jeton-aria";
    private InMemoryStorage storage;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        storage = DemoData.seed(InMemoryStorage.empty());
        return new LobbyInstaller(storage).install(new ResourceConfig());
    }

    private Response selectionner(String lobbyId, String playerId, String token, Object corps) {
        var requete = target("/lobbies/" + lobbyId + "/players/" + playerId + "/hero").request(MediaType.APPLICATION_JSON);
        if (token != null) {
            requete = requete.header(HttpHeaders.AUTHORIZATION, token);
        }
        return requete.put(Entity.json(corps));
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = reponse.readEntity(Map.class);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void selectionnerSonHeros_renvoie200EtLeLobbyAJour() {
        Response reponse = selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3"));

        assertEquals(200, reponse.getStatus());
        Map<?, ?> lobby = reponse.readEntity(Map.class);
        assertEquals("l-12", lobby.get("id"));
        assertEquals("OPEN", lobby.get("state"));
        assertEquals("p-7f3a", lobby.get("hostId"));
        assertEquals(2, ((Number) lobby.get("availableSeats")).intValue());
        List<?> joueurs = (List<?>) lobby.get("players");
        assertEquals(Map.of("playerId", "p-7f3a", "pseudonym", "Aria", "hero", Map.of("id", "h-3", "name", "Thorin")),
                joueurs.get(0));
        assertNull(((Map<?, ?>) joueurs.get(1)).get("hero"));
    }

    @Test void leCourrielNApparaitJamaisDansLaReponse() {
        String json = selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3")).readEntity(String.class);

        assertEquals(-1, json.indexOf("email"));
    }

    @Test void sansJeton_401() {
        assertErreur(selectionner("l-12", "p-7f3a", null, Map.of("heroId", "h-3")), 401, "NOT_AUTHENTICATED");
        assertErreur(selectionner("l-12", "p-7f3a", "Bearer inconnu", Map.of("heroId", "h-3")), 401, "NOT_AUTHENTICATED");
    }

    @Test void heroIdAbsent_400() {
        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of()), 400, "INVALID_REQUEST");
        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", " ")), 400, "INVALID_REQUEST");
    }

    @Test void jsonMalForme_400() {
        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, "{pas du json"), 400, "INVALID_REQUEST");
    }

    @Test void selectionnerPourUnAutreJoueur_403() {
        assertErreur(selectionner("l-12", "p-91bc", TOKEN_ARIA, Map.of("heroId", "h-8")), 403, "FORBIDDEN");
    }

    @Test void selectionnerLeHerosDUnAutreJoueur_403() {
        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-8")), 403, "FORBIDDEN");
    }

    @Test void lobbyOuHerosInexistant_404() {
        assertErreur(selectionner("l-999", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3")), 404, "LOBBY_NOT_FOUND");
        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-999")), 404, "HERO_NOT_FOUND");
    }

    @Test void joueurPasMembreDuLobby_404() {
        storage.lobbies().save(new Lobby(new LobbyId("l-15"), List.of(Member.withoutHero(new PlayerId("p-91bc"))),
                LobbyState.OPEN));

        assertErreur(selectionner("l-15", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3")), 404, "PLAYER_NOT_IN_LOBBY");
    }

    @Test void herosDejaDansUnePartieEnCours_409() {
        storage.activeGames().engage(new HeroId("h-3"));

        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3")), 409, "HERO_IN_GAME");
    }

    @Test void partieDejaLancee_409() {
        storage.lobbies().save(new Lobby(new LobbyId("l-12"), List.of(Member.withoutHero(ARIA)), LobbyState.STARTED));

        assertErreur(selectionner("l-12", "p-7f3a", TOKEN_ARIA, Map.of("heroId", "h-3")), 409, "GAME_ALREADY_STARTED");
    }

    @Test void uneRouteInconnueResteUn404_etPasUn500() {
        assertEquals(404, target("/inconnue").request().get().getStatus());
    }
}
