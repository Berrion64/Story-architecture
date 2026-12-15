package epic.equipment.api;

import epic.config.ApplicationContext;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.glassfish.jersey.test.JerseyTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class EquipmentResourceTest extends JerseyTest {

    private static final String EMAIL = "equipment@example.com";
    private static final String PASSWORD = "TestPassword123!";
    private String token;

    @Override
    protected Application configure() {
        return ApplicationContext.createResourceConfig();
    }

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();
        createPlayer();
        token = login();
    }

    @AfterEach
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsOk() {
        try (Response response = authenticatedRequest().get()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsJson() {
        try (Response response = authenticatedRequest().get()) {
            assertThat(response.getStatus()).isEqualTo(200);

            assertThat(response.getMediaType()
                    .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                    .isTrue();
        }
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsNineEquipment() {
        JsonArray catalog = getCatalog();

        assertThat(catalog).hasSize(9);
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsExpectedIdentifiers() {
        JsonArray catalog = getCatalog();

        List<String> identifiers = catalog.stream()
                .map(value -> value.asJsonObject().getString("id"))
                .toList();

        assertThat(identifiers).containsExactly(
                "longsword",
                "axe",
                "mace",
                "dagger",
                "bow",
                "staff",
                "leather-armor",
                "chain-mail",
                "healing-potion"
        );
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsExpectedWeapon() {
        JsonObject weapon = findEquipment("longsword");

        assertThat(weapon.getString("name")).isEqualTo("Épée longue");
        assertThat(weapon.getString("type")).isEqualTo("WEAPON");
        assertThat(weapon.getString("damageDie")).isEqualTo("1d8");
        assertThat(weapon.getString("ability")).isEqualTo("STRENGTH");

        assertThat(weapon.keySet()).containsExactly(
                "id", "name", "type", "damageDie", "ability"
        );
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsExpectedLightArmor() {
        JsonObject armor = findEquipment("leather-armor");

        assertThat(armor.getString("name")).isEqualTo("Armure de cuir");
        assertThat(armor.getString("type")).isEqualTo("ARMOR");
        assertThat(armor.getString("category")).isEqualTo("LIGHT");
        assertThat(armor.getInt("baseArmorClass")).isEqualTo(11);
        assertThat(armor.getString("ability")).isEqualTo("DEXTERITY");

        assertThat(armor.keySet()).containsExactly(
                "id", "name", "type", "category",
                "baseArmorClass", "ability"
        );
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsHeavyArmorWithNullAbility() {
        JsonObject armor = findEquipment("chain-mail");

        assertThat(armor.getString("name")).isEqualTo("Armure de mailles");
        assertThat(armor.getString("type")).isEqualTo("ARMOR");
        assertThat(armor.getString("category")).isEqualTo("HEAVY");
        assertThat(armor.getInt("baseArmorClass")).isEqualTo(16);
        assertThat(armor.containsKey("ability")).isTrue();
        assertThat(armor.isNull("ability")).isTrue();

        assertThat(armor.keySet()).containsExactly(
                "id", "name", "type", "category",
                "baseArmorClass", "ability"
        );
    }

    @Test
    void givenCatalog_whenGettingEquipment_thenReturnsExpectedPotion() {
        JsonObject potion = findEquipment("healing-potion");

        assertThat(potion.getString("name")).isEqualTo("Potion de soin");
        assertThat(potion.getString("type")).isEqualTo("POTION");
        assertThat(potion.getString("healing")).isEqualTo("2d4 + 2");

        assertThat(potion.keySet()).containsExactly(
                "id", "name", "type", "healing"
        );
    }

    @Test
    void givenCatalog_whenGettingEquipmentTwice_thenReturnsSameCatalog() {
        JsonArray firstCatalog = getCatalog();
        JsonArray secondCatalog = getCatalog();

        assertThat(firstCatalog).isEqualTo(secondCatalog);
    }

    @Test
    void givenCatalog_whenDeletingEquipmentCollection_thenReturnsMethodNotAllowed() {
        try (Response response = authenticatedRequest().delete()) {
            assertThat(response.getStatus()).isEqualTo(405);
        }
    }

    @Test
    void givenNoToken_whenGettingEquipment_thenReturnsUnauthorized() {
        try (Response response = target("equipment")
                .request(MediaType.APPLICATION_JSON)
                .get()) {

            assertThat(response.getStatus()).isEqualTo(401);
        }
    }

    @Test
    void givenInvalidToken_whenGettingEquipment_thenReturnsUnauthorized() {
        try (Response response = target("equipment")
                .request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .get()) {

            assertThat(response.getStatus()).isEqualTo(401);
        }
    }

    private void createPlayer() {
        String body = Json.createObjectBuilder()
                .add("pseudonym", "EquipmentTester")
                .add("email", EMAIL)
                .add("password", PASSWORD)
                .build()
                .toString();

        try (Response response = target("players")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(body))) {

            assertThat(response.getStatus()).isEqualTo(201);
        }
    }

    private String login() {
        String body = Json.createObjectBuilder()
                .add("email", EMAIL)
                .add("password", PASSWORD)
                .build()
                .toString();

        try (Response response = target("sessions")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(body))) {

            assertThat(response.getStatus()).isEqualTo(201);

            String content = response.readEntity(String.class);

            try (var reader = Json.createReader(
                    new StringReader(content))) {

                String sessionToken = reader.readObject()
                        .getString("token");

                assertThat(sessionToken).isNotEmpty();

                return sessionToken;
            }
        }
    }

    private Invocation.Builder authenticatedRequest() {
        return target("equipment")
                .request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private JsonArray getCatalog() {
        try (Response response = authenticatedRequest().get()) {

            assertThat(response.getStatus()).isEqualTo(200);

            String content = response.readEntity(String.class);

            try (var reader = Json.createReader(
                    new StringReader(content))) {

                return reader.readArray();
            }
        }
    }

    private JsonObject findEquipment(String id) {
        return getCatalog().stream()
                .map(value -> value.asJsonObject())
                .filter(equipment -> equipment.getString("id").equals(id))
                .findFirst()
                .orElseThrow();
    }
}