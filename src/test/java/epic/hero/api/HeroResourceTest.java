package epic.hero.api;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.api.fixtures.CreateHeroRequestBuilder.CHOSEN_MAXIMUM;
import static epic.hero.api.fixtures.CreateHeroRequestBuilder.CHOSEN_MINIMUM;
import static epic.hero.api.fixtures.CreateHeroRequestBuilder.aHeroRequest;
import static epic.hero.api.fixtures.PlayerFixture.ARIA_ID;
import static epic.hero.api.fixtures.PlayerFixture.ARIA_TOKEN;
import static epic.hero.api.fixtures.PlayerFixture.BRAM_TOKEN;
import static epic.hero.api.fixtures.PlayerFixture.CARA_TOKEN;
import static epic.hero.api.fixtures.PlayerFixture.UNKNOWN_TOKEN;

import epic.hero.infrastructure.DemoData;
import epic.hero.infrastructure.InMemoryStorage;
import epic.hero.installer.HeroInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeroResourceTest extends JerseyTest {

    private static final GenericType<List<HeroSummaryResponse>> HEROES = new GenericType<>() {};

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        return new HeroInstaller(DemoData.seed(InMemoryStorage.empty())).install(new ResourceConfig());
    }

    @BeforeEach
    void startServer() throws Exception {
        super.setUp();
    }

    @AfterEach
    void stopServer() throws Exception {
        super.tearDown();
    }

    @Test
    void createHero_validRequest_returns201WithLocation() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getLocation()).isNotNull();
    }

    @Test
    void createHero_validRequest_locationPointsToTheCreatedHero() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        HeroResponse hero = response.readEntity(HeroResponse.class);

        assertThat(response.getLocation().getPath()).endsWith("/heroes/" + hero.id());
    }

    @Test
    void createHero_validRequest_returnsTheSheetOfTheNewHero() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        HeroResponse hero = response.readEntity(HeroResponse.class);

        assertThat(hero.id()).isNotEmpty();
        assertThat(hero.playerId()).isEqualTo(ARIA_ID);
        assertThat(hero.name()).isEqualTo("Borin");
        assertThat(hero.species()).isEqualTo("DWARF");
        assertThat(hero.heroClass()).isEqualTo("WARRIOR");
        assertThat(hero.level()).isEqualTo(1);
        assertThat(hero.experience()).isEqualTo(0);
    }

    @Test
    void createHero_validRequest_addsTheSpeciesBonusesAndShowsTheModifiers() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        HeroResponse hero = response.readEntity(HeroResponse.class);

        assertThat(hero.abilities().strength()).isEqualTo(new HeroResponse.Ability(16, 3));
        assertThat(hero.abilities().dexterity()).isEqualTo(new HeroResponse.Ability(12, 1));
        assertThat(hero.abilities().constitution()).isEqualTo(new HeroResponse.Ability(16, 3));
        assertThat(hero.abilities().intelligence()).isEqualTo(new HeroResponse.Ability(8, -1));
        assertThat(hero.abilities().wisdom()).isEqualTo(new HeroResponse.Ability(10, 0));
        assertThat(hero.abilities().charisma()).isEqualTo(new HeroResponse.Ability(10, 0));
    }

    @Test
    void createHero_validRequest_startsAtFullHitPoints() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        HeroResponse hero = response.readEntity(HeroResponse.class);

        assertThat(hero.hitPoints()).isEqualTo(new HeroResponse.HitPoints(15, 15));
    }

    @Test
    void createHero_warrior_isEquippedAndHasTheStarterItemsInItsInventory() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        HeroResponse hero = response.readEntity(HeroResponse.class);

        HeroResponse.Equipment longsword = new HeroResponse.Equipment("longsword", "Épée longue");
        HeroResponse.Equipment chainMail = new HeroResponse.Equipment("chain-mail", "Armure de mailles");
        assertThat(hero.weapon()).isEqualTo(longsword);
        assertThat(hero.armor()).isEqualTo(chainMail);
        assertThat(hero.inventory()).containsExactly(longsword, chainMail).inOrder();
    }

    @Test
    void createHero_ranger_receivesABowAndLeatherArmor() {
        CreateHeroRequest request = aHeroRequest().ofSpecies("ELF").ofClass("RANGER").build();

        HeroResponse hero = postHero(ARIA_TOKEN, request).readEntity(HeroResponse.class);

        assertThat(hero.weapon()).isEqualTo(new HeroResponse.Equipment("bow", "Arc"));
        assertThat(hero.armor()).isEqualTo(new HeroResponse.Equipment("leather-armor", "Armure de cuir"));
    }

    @Test
    void createHero_orcWithIntelligenceAtChosenMinimum_endsWithTwo() {
        CreateHeroRequest request = aHeroRequest().ofSpecies("ORC").withIntelligence(CHOSEN_MINIMUM).build();

        HeroResponse hero = postHero(ARIA_TOKEN, request).readEntity(HeroResponse.class);

        assertThat(hero.abilities().intelligence().score()).isEqualTo(CHOSEN_MINIMUM - 1);
    }

    @Test
    void createHero_aPlayerCanCreateSeveralHeroes() {
        Response first = postHero(ARIA_TOKEN, aHeroRequest().withName("Borin").build());
        Response second = postHero(ARIA_TOKEN, aHeroRequest().withName("Dwalin").build());

        assertThat(first.getStatus()).isEqualTo(201);
        assertThat(second.getStatus()).isEqualTo(201);
    }

    @Test
    void createHero_acceptsTheDocumentedJson() throws IOException {
        Response response = postRaw(ARIA_TOKEN, readJson("borin.json"));

        assertThat(response.getStatus()).isEqualTo(201);
    }

    @Test
    void createHero_withoutToken_returns401() {
        Response response = target("/heroes").request(MediaType.APPLICATION_JSON)
                .post(Entity.json(aHeroRequest().build()));

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void createHero_unknownToken_returns401() {
        Response response = postHero(UNKNOWN_TOKEN, aHeroRequest().build());

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void createHero_withoutName_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withName(null).build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_withoutSpecies_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().ofSpecies(null).build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_withoutAbilities_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withoutAbilities().build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_withoutOneAbilityScore_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withStrength(null).build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_unknownSpecies_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().ofSpecies("GOBLIN").build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_unknownClass_returns400() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().ofClass("MAGE").build());

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_malformedJson_returns400() {
        Response response = postRaw(ARIA_TOKEN, "{\"name\": ");

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_emptyBody_returns400() {
        Response response = postRaw(ARIA_TOKEN, "");

        assertError(response, 400, "INVALID_REQUEST");
    }

    @Test
    void createHero_blankName_returns422() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withName("   ").build());

        assertError(response, 422, "INVALID_HERO_NAME");
    }

    @Test
    void createHero_nameWithDigits_returns422() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withName("Borin2").build());

        assertError(response, 422, "INVALID_HERO_NAME");
    }

    @Test
    void createHero_chosenScoreBelowMinimum_returns422() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withStrength(CHOSEN_MINIMUM - 1).build());

        assertError(response, 422, "INVALID_ABILITY_SCORE");
    }

    @Test
    void createHero_chosenScoreAboveMaximum_returns422() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withStrength(CHOSEN_MAXIMUM + 1).build());

        assertError(response, 422, "INVALID_ABILITY_SCORE");
    }

    @Test
    void createHero_nameTakenByAnotherPlayer_returns409() {
        Response response = postHero(BRAM_TOKEN, aHeroRequest().withName("Thorin").build());

        assertError(response, 409, "HERO_NAME_TAKEN");
    }

    @Test
    void createHero_nameTakenByTheSamePlayer_returns409() {
        Response response = postHero(ARIA_TOKEN, aHeroRequest().withName("Thorin").build());

        assertError(response, 409, "HERO_NAME_TAKEN");
    }

    @Test
    void createHero_nameTakenInAnotherCase_returns409() {
        Response response = postHero(BRAM_TOKEN, aHeroRequest().withName("tHORIN").build());

        assertError(response, 409, "HERO_NAME_TAKEN");
    }

    @Test
    void createHero_afterARefusedRequest_theNameIsStillFree() {
        postHero(ARIA_TOKEN, aHeroRequest().withStrength(CHOSEN_MAXIMUM + 1).build());

        Response response = postHero(ARIA_TOKEN, aHeroRequest().build());

        assertThat(response.getStatus()).isEqualTo(201);
    }

    @Test
    void createHero_nameOfAHeroCreatedThroughTheApi_isTakenToo() {
        postHero(ARIA_TOKEN, aHeroRequest().build());

        Response response = postHero(BRAM_TOKEN, aHeroRequest().build());

        assertError(response, 409, "HERO_NAME_TAKEN");
    }

    @Test
    void listHeroes_playerWithHeroes_returns200WithTheirSummariesFromTheOldestToTheNewest() {
        Response response = getHeroes(ARIA_TOKEN);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(HEROES)).containsExactly(
                new HeroSummaryResponse("h-3", "Thorin", "DWARF", "WARRIOR", 1),
                new HeroSummaryResponse("h-4", "Lyra", "ELF", "RANGER", 1)).inOrder();
    }

    @Test
    void listHeroes_returnsJson() {
        Response response = getHeroes(ARIA_TOKEN);

        assertThat(response.getMediaType().toString()).contains(MediaType.APPLICATION_JSON);
    }

    @Test
    void listHeroes_doesNotExposeTheFullSheets() {
        String json = getHeroes(ARIA_TOKEN).readEntity(String.class);

        assertThat(json).doesNotContain("abilities");
        assertThat(json).doesNotContain("hitPoints");
        assertThat(json).doesNotContain("inventory");
        assertThat(json).doesNotContain("playerId");
    }

    @Test
    void listHeroes_returnsOnlyTheHeroesOfTheConnectedPlayer() {
        Response response = getHeroes(BRAM_TOKEN);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(HEROES)).containsExactly(
                new HeroSummaryResponse("h-8", "Eldrin", "ELF", "RANGER", 1),
                new HeroSummaryResponse("h-9", "Garrok", "ORC", "WARRIOR", 1)).inOrder();
    }

    @Test
    void listHeroes_playerWithoutHero_returns200WithAnEmptyArray() {
        Response response = getHeroes(CARA_TOKEN);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(String.class)).isEqualTo("[]");
    }

    @Test
    void listHeroes_afterACreation_theNewHeroComesLast() {
        postHero(CARA_TOKEN, aHeroRequest().build());
        postHero(CARA_TOKEN, aHeroRequest().withName("Mira").build());

        Response response = getHeroes(CARA_TOKEN);

        List<HeroSummaryResponse> heroes = response.readEntity(HEROES);
        assertThat(heroes.stream().map(HeroSummaryResponse::name).toList()).containsExactly("Borin", "Mira").inOrder();
    }

    @Test
    void listHeroes_aHeroCreatedByAnotherPlayer_isNotListed() {
        postHero(BRAM_TOKEN, aHeroRequest().build());

        Response response = getHeroes(ARIA_TOKEN);

        assertThat(response.readEntity(HEROES)).hasSize(2);
    }

    @Test
    void listHeroes_withoutToken_returns401() {
        Response response = target("/heroes").request(MediaType.APPLICATION_JSON).get();

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void listHeroes_unknownToken_returns401() {
        Response response = getHeroes(UNKNOWN_TOKEN);

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void getHero_heroOfTheConnectedPlayer_returns200WithTheFullSheet() {
        Response response = getHero(ARIA_TOKEN, "h-3");

        assertThat(response.getStatus()).isEqualTo(200);
        HeroResponse hero = response.readEntity(HeroResponse.class);
        assertThat(hero.id()).isEqualTo("h-3");
        assertThat(hero.playerId()).isEqualTo(ARIA_ID);
        assertThat(hero.name()).isEqualTo("Thorin");
        assertThat(hero.species()).isEqualTo("DWARF");
        assertThat(hero.heroClass()).isEqualTo("WARRIOR");
        assertThat(hero.level()).isEqualTo(1);
        assertThat(hero.experience()).isEqualTo(0);
        assertThat(hero.abilities().strength()).isEqualTo(new HeroResponse.Ability(16, 3));
        assertThat(hero.abilities().intelligence()).isEqualTo(new HeroResponse.Ability(8, -1));
        assertThat(hero.hitPoints()).isEqualTo(new HeroResponse.HitPoints(15, 15));
        assertThat(hero.weapon()).isEqualTo(new HeroResponse.Equipment("longsword", "Épée longue"));
        assertThat(hero.armor()).isEqualTo(new HeroResponse.Equipment("chain-mail", "Armure de mailles"));
        assertThat(hero.inventory()).hasSize(2);
    }

    @Test
    void getHero_anotherHeroOfTheSamePlayer_returnsItsOwnSheet() {
        HeroResponse hero = getHero(ARIA_TOKEN, "h-4").readEntity(HeroResponse.class);

        assertThat(hero.name()).isEqualTo("Lyra");
        assertThat(hero.heroClass()).isEqualTo("RANGER");
        assertThat(hero.abilities().dexterity()).isEqualTo(new HeroResponse.Ability(17, 3));
        assertThat(hero.hitPoints()).isEqualTo(new HeroResponse.HitPoints(11, 11));
        assertThat(hero.weapon()).isEqualTo(new HeroResponse.Equipment("bow", "Arc"));
    }

    @Test
    void getHero_followingTheLocationOfACreatedHero_returnsTheSameSheet() {
        Response created = postHero(ARIA_TOKEN, aHeroRequest().build());
        HeroResponse sheetAtCreation = created.readEntity(HeroResponse.class);

        Response response = target(created.getLocation().getPath()).request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN)
                .get();

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(HeroResponse.class)).isEqualTo(sheetAtCreation);
    }

    @Test
    void getHero_returnsJson() {
        Response response = getHero(ARIA_TOKEN, "h-3");

        assertThat(response.getMediaType().toString()).contains(MediaType.APPLICATION_JSON);
    }

    @Test
    void getHero_heroOfAnotherPlayer_returns403() {
        Response response = getHero(ARIA_TOKEN, "h-8");

        assertError(response, 403, "FORBIDDEN");
    }

    @Test
    void getHero_heroOfAnotherPlayer_doesNotRevealItsSheet() {
        String json = getHero(ARIA_TOKEN, "h-8").readEntity(String.class);

        assertThat(json).doesNotContain("Eldrin");
        assertThat(json).doesNotContain("abilities");
    }

    @Test
    void getHero_unknownHero_returns404() {
        Response response = getHero(ARIA_TOKEN, "h-404");

        assertError(response, 404, "HERO_NOT_FOUND");
    }

    @Test
    void getHero_withoutToken_returns401() {
        Response response = target("/heroes/h-3").request(MediaType.APPLICATION_JSON).get();

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void getHero_unknownToken_returns401() {
        Response response = getHero(UNKNOWN_TOKEN, "h-3");

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void getHero_unknownHeroWithoutToken_returns401() {
        Response response = target("/heroes/h-404").request(MediaType.APPLICATION_JSON).get();

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void getHero_heroOfAnotherPlayerWithoutToken_returns401() {
        Response response = target("/heroes/h-8").request(MediaType.APPLICATION_JSON).get();

        assertError(response, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void getHero_playerWithoutHeroAskingForAnExistingHero_returns403() {
        Response response = getHero(CARA_TOKEN, "h-3");

        assertError(response, 403, "FORBIDDEN");
    }

    @Test
    void unknownRoute_returns404() {
        Response response = target("/unknown").request(MediaType.APPLICATION_JSON).get();

        assertThat(response.getStatus()).isEqualTo(404);
    }

    private Response postHero(String token, CreateHeroRequest request) {
        return target("/heroes").request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, token)
                .post(Entity.json(request));
    }

    private Response getHeroes(String token) {
        return target("/heroes").request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, token)
                .get();
    }

    private Response getHero(String token, String heroId) {
        return target("/heroes/" + heroId).request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, token)
                .get();
    }

    private Response postRaw(String token, String json) {
        return target("/heroes").request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, token)
                .post(Entity.entity(json, MediaType.APPLICATION_JSON));
    }

    private void assertError(Response response, int status, String code) {
        assertThat(response.getStatus()).isEqualTo(status);
        ErrorResponse error = response.readEntity(ErrorResponse.class);
        assertThat(error.error()).isEqualTo(code);
        assertThat(error.description()).isNotEmpty();
    }

    private String readJson(String file) throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/json/" + file)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
