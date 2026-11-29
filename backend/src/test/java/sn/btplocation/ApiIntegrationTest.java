package sn.btplocation;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests d'intégration sur une vraie base PostgreSQL (Flyway + JPA + sécurité JWT).
 * Base attendue : voir src/test/resources/application-test.yml (docker compose up -d).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    Flyway flyway;

    @BeforeEach
    void resetDatabase() {
        flyway.clean();
        flyway.migrate();
    }

    @Test
    void flywaySeedsCategoriesAndTheyArePublic() throws Exception {
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)));
    }

    @Test
    void registerLoginAndReadProfile() throws Exception {
        register("+221770000001", "Awa", "Diop");

        String token = login("+221770000001");
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Awa"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void duplicatePhoneIsRejected() throws Exception {
        register("+221770000002", "Moussa", "Ndiaye");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("+221770000002", "Autre", "Personne")))
                .andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        register("+221770000003", "Fatou", "Sow");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"+221770000003\",\"password\":\"mauvais-mdp\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointsRequireToken() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/equipments").contentType(MediaType.APPLICATION_JSON).content(equipmentBody("X")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerCreatesEquipmentVisibleInPublicSearch() throws Exception {
        register("+221770000004", "Ibrahima", "Fall");
        String token = login("+221770000004");

        mvc.perform(post("/api/equipments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(equipmentBody("Bétonnière 350 L")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currency").value("XOF"));

        mvc.perform(get("/api/equipments").param("q", "bétonnière").param("region", "dakar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].categoryName").value("Bétonnières"));
    }

    @Test
    void onlyOwnerCanUpdateEquipment() throws Exception {
        register("+221770000005", "Owner", "One");
        register("+221770000006", "Other", "Two");
        String ownerToken = login("+221770000005");
        String otherToken = login("+221770000006");

        String created = mvc.perform(post("/api/equipments").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(equipmentBody("Compacteur")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(created, "$.id");

        mvc.perform(put("/api/equipments/" + id).header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON).content(equipmentBody("Piraté")))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/equipments/" + id).header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(equipmentBody("Compacteur v2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Compacteur v2"));
    }

    @Test
    void creatingCategoryRequiresAdmin() throws Exception {
        register("+221770000007", "Simple", "User");
        String token = login("+221770000007");
        mvc.perform(post("/api/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Nacelles\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidRegistrationReturnsFieldErrors() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountType\":\"COMPANY\",\"phone\":\"abc\",\"password\":\"123\",\"acceptTerms\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    // ---------------------------------------------------------------------------------

    private void register(String phone, String firstName, String lastName) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(phone, firstName, lastName)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.expiresIn").value(greaterThanOrEqualTo(1)));
    }

    private String login(String phone) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + phone + "\",\"password\":\"motdepasse123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    private static String registerBody(String phone, String firstName, String lastName) {
        return """
                {"accountType":"INDIVIDUAL","firstName":"%s","lastName":"%s","phone":"%s",
                 "password":"motdepasse123","acceptTerms":true}
                """.formatted(firstName, lastName, phone);
    }

    private static String equipmentBody(String name) {
        return """
                {"categoryId":1,"name":"%s","brand":"Altrad","model":"B350","condition":"GOOD",
                 "knownDefects":"Peinture écaillée","rentalPrice":15000,"priceUnit":"DAY",
                 "region":"Dakar","commune":"Pikine"}
                """.formatted(name);
    }
}
