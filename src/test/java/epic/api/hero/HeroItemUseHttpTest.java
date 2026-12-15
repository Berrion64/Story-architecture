package epic.api.hero;

import epic.application.player.session.TokenService;
import epic.domain.des.Des;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.entity.Player;
import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.repository.PlayerRepository;
import epic.domain.player.security.PasswordHash;
import epic.equipment.infrastructure.InMemoryEquipmentRepository;
import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;
import epic.game.infrastructure.GameParticipationAdapter;
import epic.game.infrastructure.InMemoryGameRepository;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.infrastructure.security.Argon2PasswordHasher;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.HeroItemUseInstaller;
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

class HeroItemUseHttpTest extends JerseyTest {

    private final CatalogueMemoire catalogue = CatalogueMemoire.parDefaut();
    private HeroRepository heroes;
    private InMemoryGameRepository games;
    private String tokenAria;
    private String tokenBram;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        PlayerRepository players = new InMemoryPlayerRepository();
        heroes = new InMemoryHeroRepository();
        games = new InMemoryGameRepository();
        TokenService tokens = new HmacJwtTokenService();

        tokenAria = tokens.issue(register(players, "Aria", "aria@mail.com"));
        tokenBram = tokens.issue(register(players, "Bram", "bram@mail.com"));

        Des dice = (nb, faces, bonus) -> new Des.ResultatDe(4 + bonus, List.of(1, 3), bonus);

        ResourceConfig config = new ResourceConfig();
        config.register(JacksonFeature.withoutExceptionMappers());
        new PlayerHeroInstaller().register(config, players, heroes, new Argon2PasswordHasher(), tokens);
        new HeroItemUseInstaller().register(
                config,
                heroes,
                new InMemoryEquipmentRepository(),
                new GameParticipationAdapter(games),
                dice
        );

        return config;
    }

    private static PlayerId register(PlayerRepository players, String pseudonym, String email) {
        PlayerId id = PlayerId.generate();
        players.save(new Player(id, new Pseudonym(pseudonym), new Email(email), new PasswordHash("hash")));
        return id;
    }

    private Hero createThorin() {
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

        Map<?, ?> sheet = target("/heroes").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAria)
                .post(Entity.json(body))
                .readEntity(Map.class);

        return heroes.findById(HeroId.from((String) sheet.get("id"))).orElseThrow();
    }

    private Response use(String heroId, String token, Object body) {
        var request = target("/heroes/" + heroId + "/item-uses").request();
        if (token != null) {
            request = request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return request.post(Entity.json(body));
    }

    private static Map<String, String> equipment(String id) {
        return Map.of("equipmentId", id);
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
    void boireUnePotion_200_soinEtPointsDeVie() {
        Hero thorin = createThorin();
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        thorin.takeDamage(8);

        Response reponse = use(thorin.getId().toString(), tokenAria, equipment("healing-potion"));

        assertEquals(200, reponse.getStatus());
        Map<?, ?> corps = reponse.readEntity(Map.class);
        assertEquals("healing-potion", corps.get("equipmentId"));
        assertEquals(6, entier(corps.get("healed")));
        Map<?, ?> pointsDeVie = (Map<?, ?>) corps.get("hitPoints");
        assertEquals(13, entier(pointsDeVie.get("current")));
        assertEquals(15, entier(pointsDeVie.get("max")));
        assertEquals(2, thorin.nombreObjets());
    }

    @Test
    void boireUnePotion_sansPotion_409() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), tokenAria, equipment("healing-potion")),
                409, "ITEM_NOT_IN_INVENTORY");
    }

    @Test
    void utiliserUneArmeOuUneArmure_422() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), tokenAria, equipment("longsword")), 422, "ITEM_NOT_USABLE");
        assertErreur(use(thorin.getId().toString(), tokenAria, equipment("chain-mail")), 422, "ITEM_NOT_USABLE");
    }

    @Test
    void equipementHorsCatalogue_404() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), tokenAria, equipment("elixir")), 404, "EQUIPMENT_NOT_FOUND");
    }

    @Test
    void equipementAbsentDeLaRequete_400() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), tokenAria, Map.of()), 400, "INVALID_REQUEST");
        assertErreur(use(thorin.getId().toString(), tokenAria, equipment(" ")), 400, "INVALID_REQUEST");
    }

    @Test
    void herosDUnAutreJoueur_403() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), tokenBram, equipment("healing-potion")), 403, "FORBIDDEN");
    }

    @Test
    void herosInexistant_404() {
        assertErreur(use(UUID.randomUUID().toString(), tokenAria, equipment("healing-potion")),
                404, "HERO_NOT_FOUND");
    }

    @Test
    void sansJeton_401() {
        Hero thorin = createThorin();

        assertErreur(use(thorin.getId().toString(), null, equipment("healing-potion")), 401, "NOT_AUTHENTICATED");
    }

    @Test
    void herosEliminePendantUnePartieEnCours_409() {
        Hero thorin = createThorin();
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        Game game = new Game(new GameId("g-1"), "l-1", List.of(
                new GameParticipant(thorin.getId().toString(), "Thorin", "p-1", 1, HitPoints.full(15)),
                new GameParticipant(UUID.randomUUID().toString(), "Bram", "p-2", 1, HitPoints.full(10)),
                new GameParticipant(UUID.randomUUID().toString(), "Cara", "p-3", 1, HitPoints.full(10))
        ));
        game.applyDamage(thorin.getId().toString(), 15);
        games.save(game);

        assertErreur(use(thorin.getId().toString(), tokenAria, equipment("healing-potion")),
                409, "HERO_OUT_OF_COMBAT");
        assertEquals(3, thorin.nombreObjets());
    }

    @Test
    void herosDeboutPendantUnePartieEnCours_peutBoire() {
        Hero thorin = createThorin();
        thorin.ajouterObjet(catalogue.creer("potion_soin"));
        games.save(new Game(new GameId("g-1"), "l-1", List.of(
                new GameParticipant(thorin.getId().toString(), "Thorin", "p-1", 1, HitPoints.full(15)),
                new GameParticipant(UUID.randomUUID().toString(), "Bram", "p-2", 1, HitPoints.full(10))
        )));

        assertEquals(200, use(thorin.getId().toString(), tokenAria, equipment("healing-potion")).getStatus());
    }
}
