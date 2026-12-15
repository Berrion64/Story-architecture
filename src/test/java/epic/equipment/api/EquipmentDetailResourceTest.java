package epic.equipment.api;

import epic.config.ApplicationContext;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.glassfish.jersey.test.JerseyTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;

class EquipmentDetailResourceTest extends JerseyTest {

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
    void givenExistingEquipmentId_whenGettingEquipment_thenReturns200() {
        try (Response response = authenticatedRequest("longsword").get()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    void givenExistingEquipmentId_whenGettingEquipment_thenReturnsJson() {
        try (Response response = authenticatedRequest("longsword").get()) {
            assertThat(response.getStatus()).isEqualTo(200);

            assertThat(response.getMediaType()
                    .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                    .isTrue();
        }
    }

    @Test
    void givenWeaponId_whenGettingEquipment_thenReturnsWeapon() {
        JsonObject equipment = getEquipment("longsword");

        assertThat(equipment.getString("id"))
                .isEqualTo("longsword");

        assertThat(equipment.getString("name"))
                .isEqualTo("Épée longue");

        assertThat(equipment.getString("type"))
                .isEqualTo("WEAPON");

        assertThat(equipment.getString("damageDie"))
                .isEqualTo("1d8");

        assertThat(equipment.getString("ability"))
                .isEqualTo("STRENGTH");

        assertThat(equipment.keySet()).isEqualTo(
                Set.of("id", "name", "type", "damageDie", "ability")
        );
    }

    @Test
    void givenLightArmorId_whenGettingEquipment_thenReturnsLightArmor() {
        JsonObject equipment = getEquipment("leather-armor");

        assertThat(equipment.getString("id"))
                .isEqualTo("leather-armor");

        assertThat(equipment.getString("name"))
                .isEqualTo("Armure de cuir");

        assertThat(equipment.getString("type"))
                .isEqualTo("ARMOR");

        assertThat(equipment.getString("category"))
                .isEqualTo("LIGHT");

        assertThat(equipment.getInt("baseArmorClass"))
                .isEqualTo(11);

        assertThat(equipment.getString("ability"))
                .isEqualTo("DEXTERITY");

        assertThat(equipment.keySet()).isEqualTo(
                Set.of("id", "name", "type", "category",
                        "baseArmorClass", "ability")
        );
    }

    @Test
    void givenHeavyArmorId_whenGettingEquipment_thenReturnsHeavyArmor() {
        JsonObject equipment = getEquipment("chain-mail");

        assertThat(equipment.getString("id"))
                .isEqualTo("chain-mail");

        assertThat(equipment.getString("name"))
                .isEqualTo("Armure de mailles");

        assertThat(equipment.getString("type"))
                .isEqualTo("ARMOR");

        assertThat(equipment.getString("category"))
                .isEqualTo("HEAVY");

        assertThat(equipment.getInt("baseArmorClass"))
                .isEqualTo(16);

        assertThat(equipment.containsKey("ability")).isTrue();
        assertThat(equipment.isNull("ability")).isTrue();

        assertThat(equipment.keySet()).isEqualTo(
                Set.of("id", "name", "type", "category",
                        "baseArmorClass", "ability")
        );
    }

    @Test
    void givenPotionId_whenGettingEquipment_thenReturnsPotion() {
        JsonObject equipment = getEquipment("healing-potion");

        assertThat(equipment.getString("id"))
                .isEqualTo("healing-potion");

        assertThat(equipment.getString("name"))
                .isEqualTo("Potion de soin");

        assertThat(equipment.getString("type"))
                .isEqualTo("POTION");

        assertThat(equipment.getString("healing"))
                .isEqualTo("2d4 + 2");

        assertThat(equipment.keySet()).isEqualTo(
                Set.of("id", "name", "type", "healing")
        );
    }

    @Test
    void givenUnknownEquipmentId_whenGettingEquipment_thenReturns404() {
        try (Response response =
                     authenticatedRequest("unknown-equipment").get()) {

            assertThat(response.getStatus()).isEqualTo(404);
        }
    }

    @Test
    void givenUnknownEquipmentId_whenGettingEquipment_thenReturnsExpectedError() {
        try (Response response =
                     authenticatedRequest("unknown-equipment").get()) {

            assertThat(response.getStatus()).isEqualTo(404);

            assertThat(response.getMediaType()
                    .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                    .isTrue();

            JsonObject error = readJson(response);

            assertThat(error.getString("error"))
                    .isEqualTo("EQUIPMENT_NOT_FOUND");

            assertThat(error.getString("description"))
                    .contains("unknown-equipment");

            assertThat(error.keySet()).isEqualTo(
                    Set.of("error", "description")
            );
        }
    }

    @Test
    void givenExistingEquipmentId_whenGettingEquipmentTwice_thenReturnsSameEquipment() {
        JsonObject first = getEquipment("longsword");
        JsonObject second = getEquipment("longsword");

        assertThat(first).isEqualTo(second);
    }

    @Test
    void givenExistingEquipmentId_whenDeletingEquipment_thenReturns405() {
        try (Response response =
                     authenticatedRequest("longsword").delete()) {

            assertThat(response.getStatus()).isEqualTo(405);
        }
    }

    @Test
    void givenNoToken_whenGettingEquipment_thenReturnsUnauthorized() {
        try (Response response = target("equipment/longsword")
                .request(MediaType.APPLICATION_JSON)
                .get()) {

            assertThat(response.getStatus()).isEqualTo(401);

            assertThat(readJson(response).getString("error"))
                    .isEqualTo("NOT_AUTHENTICATED");
        }
    }

    @Test
    void givenInvalidToken_whenGettingEquipment_thenReturnsUnauthorized() {
        try (Response response = target("equipment/longsword")
                .request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token")
                .get()) {

            assertThat(response.getStatus()).isEqualTo(401);

            assertThat(readJson(response).getString("error"))
                    .isEqualTo("NOT_AUTHENTICATED");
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

            String sessionToken = readJson(response)
                    .getString("token");

            assertThat(sessionToken).isNotEmpty();

            return sessionToken;
        }
    }

    private Invocation.Builder authenticatedRequest(String equipmentId) {
        return target("equipment/" + equipmentId)
                .request(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private JsonObject getEquipment(String equipmentId) {
        try (Response response = authenticatedRequest(equipmentId).get()) {
            assertThat(response.getStatus()).isEqualTo(200);

            return readJson(response);
        }
    }

    private JsonObject readJson(Response response) {
        String content = response.readEntity(String.class);

        try (var reader = Json.createReader(new StringReader(content))) {
            return reader.readObject();
        }
    }
}