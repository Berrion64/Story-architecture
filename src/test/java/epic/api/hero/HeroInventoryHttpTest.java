package epic.api.hero;

import epic.application.player.session.TokenService;
import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHash;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.infrastructure.security.Argon2PasswordHasher;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.HeroInventoryInstaller;
import epic.installer.PlayerHeroInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeroInventoryHttpTest extends JerseyTest {

    private String tokenAria;
    private String tokenBram;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        PlayerRepository players = new InMemoryPlayerRepository();
        InMemoryHeroRepository heroes = new InMemoryHeroRepository();
        TokenService tokens = new HmacJwtTokenService();
        CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();

        tokenAria = tokens.issue(register(players, "Aria", "aria@mail.com"));
        tokenBram = tokens.issue(register(players, "Bram", "bram@mail.com"));

        ResourceConfig config = new ResourceConfig();
        config.register(JacksonFeature.withoutExceptionMappers());
        new PlayerHeroInstaller().register(
                config, players, heroes, new Argon2PasswordHasher(), tokens, catalogue);
        new HeroInventoryInstaller().register(config, heroes, new InMemoryEquipmentRepository(), catalogue);

        return config;
    }

    private static PlayerId register(PlayerRepository players, String pseudonym, String email) {
        PlayerId id = PlayerId.generate();
        players.save(new Player(id, new Pseudonym(pseudonym), new Email(email), new PasswordHash("hash")));
        return id;
    }

    private String createThorin() {
        Map<String, Object> abilities = new LinkedHashMap<>();
        abilities.put("strength", 15);
        abilities.put("dexterity", 12);
        abilities.put("constitution", 14);
        abilities.put("intelligence", 8);
        abilities.put("wisdom", 10);
        abilities.put("charisma", 10);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", "Thorin");
        body.put("species", "DWARF");
        body.put("heroClass", "WARRIOR");
        body.put("abilities", abilities);

        return (String) target("/heroes").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAria)
                .post(Entity.json(body))
                .readEntity(Map.class)
                .get("id");
    }

    private Response add(String heroId, String token, Object body) {
        var request = target("/heroes/" + heroId + "/inventory").request();
        if (token != null) {
            request = request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return request.post(Entity.json(body));
    }

    private static Map<String, String> equipment(String id) {
        return Map.of("equipmentId", id);
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> corps = reponse.readEntity(Map.class);
        assertEquals(code, corps.get("error"));
        assertNotNull(corps.get("description"));
    }

    @Test
    void ajouterUneHache_201_ficheAvecLObjetDansLInventaire() {
        String heroId = createThorin();

        Response reponse = add(heroId, tokenAria, equipment("axe"));

        assertEquals(201, reponse.getStatus());
        assertTrue(reponse.getLocation().toString().endsWith("/heroes/" + heroId));
        Map<?, ?> fiche = reponse.readEntity(Map.class);
        assertEquals(heroId, fiche.get("id"));
        assertEquals(List.of(
                Map.of("id", "longsword", "name", "Épée longue"),
                Map.of("id", "chain-mail", "name", "Armure de mailles"),
                Map.of("id", "axe", "name", "Hache")
        ), fiche.get("inventory"));
        assertEquals(Map.of("id", "longsword", "name", "Épée longue"), fiche.get("weapon"));
    }

    @Test
    void ajouterDeuxFoisLeMemeObjet_deuxExemplaires() {
        String heroId = createThorin();

        add(heroId, tokenAria, equipment("healing-potion"));
        Map<?, ?> fiche = add(heroId, tokenAria, equipment("healing-potion")).readEntity(Map.class);

        assertEquals(4, ((List<?>) fiche.get("inventory")).size());
    }

    @Test
    void inventairePlein_409() {
        String heroId = createThorin();
        for (int count = 0; count < 8; count++) {
            assertEquals(201, add(heroId, tokenAria, equipment("dagger")).getStatus());
        }

        assertErreur(add(heroId, tokenAria, equipment("axe")), 409, "INVENTORY_FULL");
    }

    @Test
    void equipementHorsCatalogue_404() {
        assertErreur(add(createThorin(), tokenAria, equipment("fireball")), 404, "EQUIPMENT_NOT_FOUND");
    }

    @Test
    void equipementAbsentDeLaRequete_400() {
        String heroId = createThorin();

        assertErreur(add(heroId, tokenAria, Map.of()), 400, "INVALID_REQUEST");
        assertErreur(add(heroId, tokenAria, equipment("")), 400, "INVALID_REQUEST");
    }

    @Test
    void herosDUnAutreJoueur_403() {
        assertErreur(add(createThorin(), tokenBram, equipment("axe")), 403, "FORBIDDEN");
    }

    @Test
    void herosInexistant_404() {
        assertErreur(add(UUID.randomUUID().toString(), tokenAria, equipment("axe")), 404, "HERO_NOT_FOUND");
    }

    @Test
    void sansJeton_401() {
        assertErreur(add(createThorin(), null, equipment("axe")), 401, "NOT_AUTHENTICATED");
    }
}
