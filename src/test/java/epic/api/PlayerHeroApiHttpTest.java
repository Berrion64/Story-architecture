package epic.api;

import epic.api.error.PlayerHeroErrorMappers.ErrorResponse;
import epic.api.hero.request.CreateHeroRequest;
import epic.api.hero.response.HeroResponse;
import epic.api.player.request.CreatePlayerRequest;
import epic.api.player.response.PlayerResponse;
import epic.api.session.request.LoginRequest;
import epic.api.session.response.SessionResponse;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.installer.PlayerHeroInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerHeroApiHttpTest extends JerseyTest {

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        ResourceConfig config = new ResourceConfig();
        new PlayerHeroInstaller().register(
                config,
                new InMemoryPlayerRepository(),
                new InMemoryHeroRepository()
        );
        return config;
    }

    @Test
    void coversStoriesJ1J2J3AndProtectedHeroEndpointsOverHttp() {
        System.out.println("[PlayerHeroApiHttpTest] 1. J1 - Creation du compte Aria (201 Created)");
        Response createAria = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("Aria", "aria@mail.com", "dragon-2026")));
        assertEquals(201, createAria.getStatus());
        String rawBody = createAria.readEntity(String.class);
        assertTrue(rawBody.contains("\"pseudonym\":\"Aria\""));
        assertTrue(rawBody.contains("\"email\":\"aria@mail.com\""));
        assertFalse(rawBody.contains("dragon-2026"));
        assertFalse(rawBody.contains("password"));
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: compte Aria cree, mot de passe absent de la reponse");

        System.out.println("[PlayerHeroApiHttpTest] 2. J1 - Creation du compte Bram (201 Created)");
        PlayerResponse bram = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("Bram", "bram@mail.com", "secret-2026")))
                .readEntity(PlayerResponse.class);
        assertEquals("Bram", bram.pseudonym());
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: compte Bram cree id=" + bram.id());

        System.out.println("[PlayerHeroApiHttpTest] 3. J1 - Verification des erreurs 400, 422 et 409");
        Response shortPassword = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("Cael", "cael@mail.com", "1234567")));
        assertEquals(422, shortPassword.getStatus());
        assertEquals("PASSWORD_TOO_SHORT", shortPassword.readEntity(ErrorResponse.class).error());

        Response duplicatePseudo = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("aria", "other@mail.com", "dragon-2026")));
        assertEquals(409, duplicatePseudo.getStatus());
        assertEquals("PSEUDONYM_TAKEN", duplicatePseudo.readEntity(ErrorResponse.class).error());

        Response duplicateEmail = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("Cael", "ARIA@MAIL.COM", "dragon-2026")));
        assertEquals(409, duplicateEmail.getStatus());
        assertEquals("EMAIL_TAKEN", duplicateEmail.readEntity(ErrorResponse.class).error());

        Response badPseudo = target("/players")
                .request()
                .post(Entity.json(new CreatePlayerRequest("ab", "cael@mail.com", "dragon-2026")));
        assertEquals(400, badPseudo.getStatus());
        assertEquals("INVALID_REQUEST", badPseudo.readEntity(ErrorResponse.class).error());
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: erreurs J1 (400, 422, 409) conformes");

        System.out.println("[PlayerHeroApiHttpTest] 4. J2 - Connexion avec Argon2id + rejet mauvais identifiants");
        Response badLogin = target("/sessions")
                .request()
                .post(Entity.json(new LoginRequest("aria@mail.com", "wrong-pass")));
        assertEquals(401, badLogin.getStatus());
        assertEquals("INVALID_CREDENTIALS", badLogin.readEntity(ErrorResponse.class).error());

        Response loginOk = target("/sessions")
                .request()
                .post(Entity.json(new LoginRequest("ARIA@MAIL.COM", "dragon-2026")));
        assertEquals(201, loginOk.getStatus());
        SessionResponse session = loginOk.readEntity(SessionResponse.class);
        assertTrue(session.token().startsWith("eyJ"));
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: session creee avec jeton JWT");

        System.out.println("[PlayerHeroApiHttpTest] 5. J2/J3 - Verification Bearer token et profil (200, 401, 403, 404)");
        Response unauthenticated = target("/players/" + session.playerId()).request().get();
        assertEquals(401, unauthenticated.getStatus());
        assertEquals("NOT_AUTHENTICATED", unauthenticated.readEntity(ErrorResponse.class).error());

        Response ownProfile = target("/players/" + session.playerId())
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .get();
        assertEquals(200, ownProfile.getStatus());
        PlayerResponse profileBody = ownProfile.readEntity(PlayerResponse.class);
        assertEquals("Aria", profileBody.pseudonym());
        assertEquals("aria@mail.com", profileBody.email());

        Response otherProfile = target("/players/" + bram.id())
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .get();
        assertEquals(403, otherProfile.getStatus());
        assertEquals("FORBIDDEN", otherProfile.readEntity(ErrorResponse.class).error());

        Response missingProfile = target("/players/" + PlayerId.generate())
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .get();
        assertEquals(404, missingProfile.getStatus());
        assertEquals("PLAYER_NOT_FOUND", missingProfile.readEntity(ErrorResponse.class).error());
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: profil 200, 401, 403, 404 conformes");

        System.out.println("[PlayerHeroApiHttpTest] 6. Routes Heros protegees par Bearer token");
        Response heroUnauth = target("/players/" + session.playerId() + "/heroes")
                .request()
                .post(Entity.json(new CreateHeroRequest(
                        "Thorin", Species.DWARF, HeroClass.WARRIOR, 14, 10, 14, 10, 10, 10
                )));
        assertEquals(401, heroUnauth.getStatus());

        Response heroForbidden = target("/players/" + bram.id() + "/heroes")
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .post(Entity.json(new CreateHeroRequest(
                        "Thorin", Species.DWARF, HeroClass.WARRIOR, 14, 10, 14, 10, 10, 10
                )));
        assertEquals(403, heroForbidden.getStatus());

        Response heroCreated = target("/players/" + session.playerId() + "/heroes")
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .post(Entity.json(new CreateHeroRequest(
                        "Thorin", Species.DWARF, HeroClass.WARRIOR, 14, 10, 14, 10, 10, 10
                )));
        assertEquals(201, heroCreated.getStatus());
        HeroResponse hero = heroCreated.readEntity(HeroResponse.class);
        assertEquals("Thorin", hero.name());

        Response heroGet = target("/players/" + session.playerId() + "/heroes/" + hero.id())
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + session.token())
                .get();
        assertEquals(200, heroGet.getStatus());
        assertEquals("Thorin", heroGet.readEntity(HeroResponse.class).name());
        System.out.println("[PlayerHeroApiHttpTest]    -> OK: creation et consultation de heros protegees par JWT");
    }
}
