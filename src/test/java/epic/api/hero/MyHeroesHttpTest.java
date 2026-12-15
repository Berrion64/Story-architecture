package epic.api.hero;

import epic.application.player.session.TokenService;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHash;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.infrastructure.security.Argon2PasswordHasher;
import epic.infrastructure.security.HmacJwtTokenService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MyHeroesHttpTest extends JerseyTest {

    private HeroRepository heroes;
    private PlayerId aria;
    private PlayerId bram;
    private String tokenAria;
    private String tokenBram;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        PlayerRepository players = new InMemoryPlayerRepository();
        heroes = new InMemoryHeroRepository();
        TokenService tokens = new HmacJwtTokenService();

        aria = register(players, "Aria", "aria@mail.com");
        bram = register(players, "Bram", "bram@mail.com");
        tokenAria = tokens.issue(aria);
        tokenBram = tokens.issue(bram);

        ResourceConfig config = new ResourceConfig();
        config.register(JacksonFeature.withoutExceptionMappers());
        new PlayerHeroInstaller().register(
                config,
                players,
                heroes,
                new Argon2PasswordHasher(),
                tokens
        );

        return config;
    }

    private static PlayerId register(PlayerRepository players, String pseudonym, String email) {
        PlayerId id = PlayerId.generate();
        players.save(new Player(
                id,
                new Pseudonym(pseudonym),
                new Email(email),
                new PasswordHash("hash")
        ));
        return id;
    }

    private static Map<String, Object> thorin() {
        return hero("Thorin", "DWARF", "WARRIOR", 15, 12, 14, 8, 10, 10);
    }

    private static Map<String, Object> hero(
            String name,
            String species,
            String heroClass,
            int strength,
            int dexterity,
            int constitution,
            int intelligence,
            int wisdom,
            int charisma
    ) {
        Map<String, Object> abilities = new LinkedHashMap<>();
        abilities.put("strength", strength);
        abilities.put("dexterity", dexterity);
        abilities.put("constitution", constitution);
        abilities.put("intelligence", intelligence);
        abilities.put("wisdom", wisdom);
        abilities.put("charisma", charisma);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("species", species);
        body.put("heroClass", heroClass);
        body.put("abilities", abilities);
        return body;
    }

    private Response create(String token, Map<String, Object> body) {
        return target("/heroes")
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .post(Entity.json(body));
    }

    private Response get(String path, String token) {
        return target(path)
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .get();
    }

    private static int entier(Object valeur) {
        return new java.math.BigDecimal(valeur.toString()).intValueExact();
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> corps = reponse.readEntity(Map.class);
        assertEquals(code, corps.get("error"));
        assertNotNull(corps.get("description"));
    }

    @Test
    void creerUnHeros_201_avecLocationEtFiche() {
        Response reponse = create(tokenAria, thorin());

        assertEquals(201, reponse.getStatus());
        Map<?, ?> fiche = reponse.readEntity(Map.class);
        String id = (String) fiche.get("id");
        assertTrue(reponse.getLocation().toString().endsWith("/heroes/" + id));
        assertEquals(aria.toString(), fiche.get("playerId"));
        assertEquals("Thorin", fiche.get("name"));
        assertEquals("DWARF", fiche.get("species"));
        assertEquals("WARRIOR", fiche.get("heroClass"));
        assertEquals(1, entier(fiche.get("level")));
        assertEquals(0, entier(fiche.get("experience")));
        Map<?, ?> force = (Map<?, ?>) ((Map<?, ?>) fiche.get("abilities")).get("strength");
        assertEquals(16, entier(force.get("score")));
        assertEquals(3, entier(force.get("modifier")));
        Map<?, ?> pointsDeVie = (Map<?, ?>) fiche.get("hitPoints");
        assertEquals(15, entier(pointsDeVie.get("current")));
        assertEquals(15, entier(pointsDeVie.get("max")));
        assertEquals("Épée longue", ((Map<?, ?>) fiche.get("weapon")).get("name"));
        assertEquals("Armure de mailles", ((Map<?, ?>) fiche.get("armor")).get("name"));
        assertEquals(2, ((List<?>) fiche.get("inventory")).size());
    }

    @Test
    void creerUnHeros_sansToken_401() {
        Response reponse = target("/heroes").request().post(Entity.json(thorin()));

        assertErreur(reponse, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void creerUnHeros_champAbsent_400() {
        Map<String, Object> corps = thorin();
        corps.remove("species");

        assertErreur(create(tokenAria, corps), 400, "INVALID_REQUEST");
    }

    @Test
    void creerUnHeros_caracteristiqueAbsente_400() {
        Map<String, Object> corps = thorin();
        ((Map<?, ?>) corps.get("abilities")).remove("charisma");

        assertErreur(create(tokenAria, corps), 400, "INVALID_REQUEST");
    }

    @Test
    void creerUnHeros_especeOuClasseInconnue_400() {
        assertErreur(create(tokenAria, hero("Thorin", "GNOME", "WARRIOR", 15, 12, 14, 8, 10, 10)),
                400, "INVALID_REQUEST");
        assertErreur(create(tokenAria, hero("Thorin", "DWARF", "PALADIN", 15, 12, 14, 8, 10, 10)),
                400, "INVALID_REQUEST");
    }

    @Test
    void creerUnHeros_nomInvalide_422() {
        assertErreur(create(tokenAria, hero("Mage123", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10)),
                422, "INVALID_HERO_NAME");
        assertErreur(create(tokenAria, hero("Thorin!", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10)),
                422, "INVALID_HERO_NAME");
        assertErreur(create(tokenAria, hero(" Thorin", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10)),
                422, "INVALID_HERO_NAME");
    }

    @Test
    void creerUnHeros_nomAccentueEtAvecEspace_201() {
        assertEquals(201, create(tokenAria,
                hero("Éowyn", "HUMAN", "RANGER", 10, 10, 10, 10, 10, 10)).getStatus());
        assertEquals(201, create(tokenAria,
                hero("Jean Pierre", "HUMAN", "RANGER", 10, 10, 10, 10, 10, 10)).getStatus());
    }

    @Test
    void creerUnHeros_caracteristiqueHorsDe3A18_422() {
        assertErreur(create(tokenAria, hero("Thorin", "DWARF", "WARRIOR", 19, 12, 14, 8, 10, 10)),
                422, "INVALID_ABILITY_SCORE");
        assertErreur(create(tokenAria, hero("Thorin", "DWARF", "WARRIOR", 15, 12, 14, 2, 10, 10)),
                422, "INVALID_ABILITY_SCORE");
    }

    @Test
    void creerUnHeros_nomDejaPrisParUnAutreJoueur_409() {
        assertEquals(201, create(tokenAria, thorin()).getStatus());

        Response reponse = create(tokenBram, hero("thorin", "ELF", "RANGER", 10, 10, 10, 10, 10, 10));

        assertErreur(reponse, 409, "HERO_NAME_TAKEN");
    }

    @Test
    void creerUnHeros_aucunHerosCreeQuandRefuse() {
        create(tokenAria, hero("Mage123", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));

        List<?> liste = get("/heroes", tokenAria).readEntity(List.class);

        assertTrue(liste.isEmpty());
    }

    @Test
    void listerSesHeros_200_dansLOrdreDeCreationEtSeulementLesSiens() {
        create(tokenAria, thorin());
        create(tokenAria, hero("Jean Pierre", "HUMAN", "RANGER", 10, 10, 10, 10, 10, 10));
        create(tokenBram, hero("Borin", "DWARF", "WARRIOR", 10, 10, 10, 10, 10, 10));

        Response reponse = get("/heroes", tokenAria);

        assertEquals(200, reponse.getStatus());
        List<?> liste = reponse.readEntity(List.class);
        assertEquals(2, liste.size());
        Map<?, ?> premier = (Map<?, ?>) liste.get(0);
        Map<?, ?> second = (Map<?, ?>) liste.get(1);
        assertEquals("Thorin", premier.get("name"));
        assertEquals("DWARF", premier.get("species"));
        assertEquals("WARRIOR", premier.get("heroClass"));
        assertEquals(1, entier(premier.get("level")));
        assertNotNull(premier.get("id"));
        assertEquals("Jean Pierre", second.get("name"));
    }

    @Test
    void listerSesHeros_aucunHeros_listeVide200() {
        Response reponse = get("/heroes", tokenAria);

        assertEquals(200, reponse.getStatus());
        assertTrue(reponse.readEntity(List.class).isEmpty());
    }

    @Test
    void listerSesHeros_sansToken_401() {
        assertErreur(target("/heroes").request().get(), 401, "NOT_AUTHENTICATED");
    }

    @Test
    void consulterUneFiche_200_etElleReflèteLEtatReel() {
        Map<?, ?> creee = create(tokenAria, thorin()).readEntity(Map.class);
        String id = (String) creee.get("id");
        heroes.findById(HeroId.from(id)).orElseThrow().takeDamage(4);

        Response premiere = get("/heroes/" + id, tokenAria);
        Response seconde = get("/heroes/" + id, tokenAria);

        assertEquals(200, premiere.getStatus());
        Map<?, ?> pointsDeVie = (Map<?, ?>) premiere.readEntity(Map.class).get("hitPoints");
        assertEquals(11, entier(pointsDeVie.get("current")));
        assertEquals(15, entier(pointsDeVie.get("max")));
        Map<?, ?> encore = (Map<?, ?>) seconde.readEntity(Map.class).get("hitPoints");
        assertEquals(11, entier(encore.get("current")));
    }

    @Test
    void consulterUneFiche_sansEquipement_armeEtArmureNulles() {
        Map<?, ?> creee = create(tokenAria,
                hero("Nue", "HUMAN", "MAGE", 10, 10, 10, 14, 10, 10)).readEntity(Map.class);

        Map<?, ?> fiche = get("/heroes/" + creee.get("id"), tokenAria).readEntity(Map.class);

        assertNull(fiche.get("armor"));
    }

    @Test
    void consulterUneFiche_heroDUnAutreJoueur_403() {
        Map<?, ?> creee = create(tokenAria, thorin()).readEntity(Map.class);

        assertErreur(get("/heroes/" + creee.get("id"), tokenBram), 403, "FORBIDDEN");
    }

    @Test
    void consulterUneFiche_heroInexistant_404() {
        assertErreur(get("/heroes/" + HeroId.generate(), tokenAria), 404, "HERO_NOT_FOUND");
        assertErreur(get("/heroes/h-3", tokenAria), 404, "HERO_NOT_FOUND");
    }

    @Test
    void consulterUneFiche_sansToken_401() {
        assertErreur(target("/heroes/" + HeroId.generate()).request().get(), 401, "NOT_AUTHENTICATED");
    }

    @Test
    void lesAnciennesRoutesDesJoueursRestentDisponibles() {
        Response reponse = target("/players/" + aria + "/heroes")
                .request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAria)
                .get();

        assertEquals(200, reponse.getStatus());
    }
}
