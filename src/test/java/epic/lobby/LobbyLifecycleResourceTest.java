package epic.lobby;

import epic.infrastructure.DepotsMemoire;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.infrastructure.ActiveGamesAdapter;
import epic.lobby.infrastructure.DemoData;
import epic.lobby.infrastructure.GameCreatorAdapter;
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

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class LobbyLifecycleResourceTest extends JerseyTest {

    private static final String TOKEN_ARIA = "Bearer jeton-aria";
    private static final String TOKEN_BRAM = "Bearer jeton-bram";
    private static final String TOKEN_CARA = "Bearer jeton-cara";

    private InMemoryStorage storage;
    private DepotsMemoire parties;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        storage = DemoData.seed(InMemoryStorage.empty());
        parties = new DepotsMemoire();

        return new LobbyInstaller(
                storage.lobbies(),
                storage.heroes(),
                storage.players(),
                new ActiveGamesAdapter(parties),
                storage.authentication(),
                new GameCreatorAdapter(parties)
        ).install(new ResourceConfig());
    }

    private Invocation.Builder requete(
            String chemin,
            String token
    ) {
        var requete = target(chemin)
                .request(MediaType.APPLICATION_JSON);

        return token == null
                ? requete
                : requete.header(HttpHeaders.AUTHORIZATION, token);
    }

    private Response quitter(
            String lobbyId,
            String playerId,
            String token
    ) {
        return requete(
                "/lobbies/" + lobbyId + "/players/" + playerId,
                token
        ).delete();
    }

    private Response demarrer(String lobbyId, String token) {
        return requete(
                "/lobbies/" + lobbyId + "/game",
                token
        ).post(null);
    }

    private Response selectionner(
            String lobbyId,
            String playerId,
            String heroId,
            String token
    ) {
        return requete(
                "/lobbies/" + lobbyId
                        + "/players/" + playerId + "/hero",
                token
        ).put(Entity.json(Map.of("heroId", heroId)));
    }

    private static void assertErreur(
            Response reponse,
            int statut,
            String code
    ) {
        assertEquals(statut, reponse.getStatus());

        Map<?, ?> erreur = reponse.readEntity(Map.class);

        assertEquals(code, erreur.get("error"));
    }

    private void preparerDeuxJoueurs() {
        assertEquals(200, selectionner(
                "l-12", ARIA.value(),
                THORIN.id().value(), TOKEN_ARIA
        ).getStatus());

        assertEquals(200, selectionner(
                "l-12", BRAM.value(),
                ELDRIN.id().value(), TOKEN_BRAM
        ).getStatus());
    }

    @Test
    void consulterLesLobbys_200() {
        Response reponse = requete(
                "/lobbies", TOKEN_CARA
        ).get();

        assertEquals(200, reponse.getStatus());

        List<?> lobbys = reponse.readEntity(List.class);

        assertTrue(lobbys.stream().anyMatch(element -> {
            Map<?, ?> lobby = (Map<?, ?>) element;
            return "l-12".equals(lobby.get("id"));
        }));
    }

    @Test
    void consulterUnLobby_200() {
        Response reponse = requete(
                "/lobbies/l-12", TOKEN_CARA
        ).get();

        assertEquals(200, reponse.getStatus());

        Map<?, ?> lobby = reponse.readEntity(Map.class);

        assertEquals("l-12", lobby.get("id"));
        assertEquals("OPEN", lobby.get("state"));
        assertEquals(ARIA.value(), lobby.get("hostId"));
    }

    @Test
    void consulterSansJeton_401() {
        assertErreur(
                requete("/lobbies", null).get(),
                401,
                "NOT_AUTHENTICATED"
        );

        assertErreur(
                requete("/lobbies/l-12", null).get(),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void consulterUnLobbyInexistant_404() {
        assertErreur(
                requete("/lobbies/l-inconnu", TOKEN_ARIA).get(),
                404,
                "LOBBY_NOT_FOUND"
        );
    }

    @Test
    void quitterUnLobby_204() {
        Response reponse = quitter(
                "l-12", BRAM.value(), TOKEN_BRAM
        );

        assertEquals(204, reponse.getStatus());
        assertFalse(reponse.hasEntity());

        assertFalse(
                storage.lobbies().get(LOBBY)
                        .containsMember(BRAM)
        );
    }

    @Test
    void quitterTransfereLeRoleDHote() {
        assertEquals(204, quitter(
                "l-12", ARIA.value(), TOKEN_ARIA
        ).getStatus());

        assertEquals(
                BRAM,
                storage.lobbies().get(LOBBY).hostId()
        );
    }

    @Test
    void retirerUnAutreJoueur_403() {
        assertErreur(
                quitter("l-12", BRAM.value(), TOKEN_ARIA),
                403,
                "FORBIDDEN"
        );
    }

    @Test
    void quitterSansJeton_401() {
        assertErreur(
                quitter("l-12", ARIA.value(), null),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void dernierDepartSupprimeLeLobby() {
        storage.lobbies().save(Lobby.open(LOBBY, ARIA));

        assertEquals(204, quitter(
                "l-12", ARIA.value(), TOKEN_ARIA
        ).getStatus());

        assertErreur(
                requete("/lobbies/l-12", TOKEN_ARIA).get(),
                404,
                "LOBBY_NOT_FOUND"
        );
    }

    @Test
    void demarrerUnePartie_201() {
        preparerDeuxJoueurs();

        Response reponse = demarrer("l-12", TOKEN_ARIA);

        assertEquals(201, reponse.getStatus());

        Map<?, ?> game = reponse.readEntity(Map.class);

        String gameId = (String) game.get("id");

        assertEquals("l-12", game.get("lobbyId"));

        assertTrue(reponse.getLocation().getPath()
                .endsWith("/games/" + gameId));

        assertEquals(2, ((List<?>) game.get("heroes")).size());

        assertEquals(
                List.of(
                        THORIN.id().value(),
                        ELDRIN.id().value()
                ),
                parties.obtenirPartie(gameId).getGroupe()
        );
    }

    @Test
    void demarrerAvecUnSeulJoueur_201() {
        storage.lobbies().save(Lobby.open(LOBBY, ARIA));

        assertEquals(200, selectionner(
                "l-12", ARIA.value(),
                THORIN.id().value(), TOKEN_ARIA
        ).getStatus());

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());
    }

    @Test
    void demarrerSansEtreHote_403() {
        preparerDeuxJoueurs();

        assertErreur(
                demarrer("l-12", TOKEN_BRAM),
                403,
                "NOT_HOST"
        );
    }

    @Test
    void demarrerSansEtrePret_409() {
        storage.lobbies().save(Lobby.open(LOBBY, ARIA));

        assertErreur(
                demarrer("l-12", TOKEN_ARIA),
                409,
                "PLAYERS_NOT_READY"
        );
    }

    @Test
    void demarrerDeuxFois_409() {
        preparerDeuxJoueurs();

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());

        assertErreur(
                demarrer("l-12", TOKEN_ARIA),
                409,
                "GAME_ALREADY_STARTED"
        );
    }

    @Test
    void demarrerSansJeton_401() {
        assertErreur(
                demarrer("l-12", null),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void lobbyLanceDisparaitDeLaListe() {
        preparerDeuxJoueurs();

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());

        Response reponse = requete(
                "/lobbies", TOKEN_CARA
        ).get();

        assertEquals(200, reponse.getStatus());

        List<?> lobbys = reponse.readEntity(List.class);

        assertFalse(lobbys.stream().anyMatch(element ->
                "l-12".equals(((Map<?, ?>) element).get("id"))
        ));
    }

    @Test
    void quitterApresDemarrage_409() {
        preparerDeuxJoueurs();

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());

        assertErreur(
                quitter("l-12", BRAM.value(), TOKEN_BRAM),
                409,
                "GAME_ALREADY_STARTED"
        );
    }

    @Test
    void rejoindreApresDemarrage_409() {
        preparerDeuxJoueurs();

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());

        assertErreur(
                requete(
                        "/lobbies/l-12/players", TOKEN_CARA
                ).post(null),
                409,
                "GAME_ALREADY_STARTED"
        );
    }

    @Test
    void changerDeHerosApresDemarrage_409() {
        preparerDeuxJoueurs();

        assertEquals(201,
                demarrer("l-12", TOKEN_ARIA).getStatus());

        assertErreur(
                selectionner(
                        "l-12", ARIA.value(),
                        LYRA.id().value(), TOKEN_ARIA
                ),
                409,
                "GAME_ALREADY_STARTED"
        );
    }
}