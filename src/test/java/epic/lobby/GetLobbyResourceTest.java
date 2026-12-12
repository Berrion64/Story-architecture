package epic.lobby;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;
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

import static epic.lobby.Fixture.ARIA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GetLobbyResourceTest extends JerseyTest {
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

    private Response consulter(String lobbyId, String token) {
        return requete("/lobbies/" + lobbyId, token).get();
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = reponse.readEntity(Map.class);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void consulterUnLobby_200AvecHoteMembresHerosEtPlacesLibres() {
        requete("/lobbies/l-12/players/p-7f3a/hero", TOKEN_ARIA).put(Entity.json(Map.of("heroId", "h-3")));

        Response reponse = consulter("l-12", TOKEN_CARA);

        assertEquals(200, reponse.getStatus());
        Map<?, ?> lobby = reponse.readEntity(Map.class);
        assertEquals("l-12", lobby.get("id"));
        assertEquals("OPEN", lobby.get("state"));
        assertEquals("p-7f3a", lobby.get("hostId"));
        assertEquals(2, lobby.get("availableSeats"));
        List<?> joueurs = (List<?>) lobby.get("players");
        assertEquals(Map.of("playerId", "p-7f3a", "pseudonym", "Aria", "hero", Map.of("id", "h-3", "name", "Thorin")),
                joueurs.get(0));
        assertEquals("Bram", ((Map<?, ?>) joueurs.get(1)).get("pseudonym"));
        assertNull(((Map<?, ?>) joueurs.get(1)).get("hero"));
    }

    @Test void consulterUnLobbyDontLaPartieEstLancee_montreLEtatStarted() {
        storage.lobbies().save(new Lobby(new LobbyId("l-12"), List.of(Member.withoutHero(ARIA)), LobbyState.STARTED));

        assertEquals("STARTED", consulter("l-12", TOKEN_ARIA).readEntity(Map.class).get("state"));
    }

    @Test void consulterUnLobbyInexistant_404() {
        assertErreur(consulter("l-999", TOKEN_ARIA), 404, "LOBBY_NOT_FOUND");
    }

    @Test void consulterUnLobbySansJeton_401() {
        assertErreur(consulter("l-12", null), 401, "NOT_AUTHENTICATED");
    }

    @Test void leCourrielNApparaitJamais() {
        assertEquals(-1, consulter("l-12", TOKEN_ARIA).readEntity(String.class).indexOf("email"));
    }

    @Test void listerLesLobbys_200AvecLesLobbysQuOnPeutRejoindre() {
        storage.lobbies().save(new Lobby(new LobbyId("l-15"), List.of(Member.withoutHero(new PlayerId("p-c204"))),
                LobbyState.OPEN));
        storage.lobbies().save(new Lobby(new LobbyId("l-20"), List.of(Member.withoutHero(new PlayerId("p-d555"))),
                LobbyState.STARTED));

        Response reponse = requete("/lobbies", TOKEN_CARA).get();

        assertEquals(200, reponse.getStatus());
        assertEquals(List.of(
                Map.of("id", "l-12", "hostId", "p-7f3a", "playerCount", 2, "maxPlayers", 4),
                Map.of("id", "l-15", "hostId", "p-c204", "playerCount", 1, "maxPlayers", 4)),
                reponse.readEntity(List.class));
    }

    @Test void listerLesLobbysSansJeton_401() {
        assertErreur(requete("/lobbies", null).get(), 401, "NOT_AUTHENTICATED");
    }
}
