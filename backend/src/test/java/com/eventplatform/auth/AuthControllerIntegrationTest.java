package com.eventplatform.auth;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrganizationRepository organizationRepository;

    @BeforeEach
    void cleanDatabase() {
        organizationRepository.deleteAll();
    }

    @Test
    void registerLoginAndMeFlowSucceeds() throws Exception {
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Acme Events",
                "email", "Admin@Acme.com",
                "password", "SecurePass123!",
                "phone", "+1-555-0100",
                "description", "Tech conference organizer"
        ));

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tokenType", is("Bearer")))
                .andExpect(jsonPath("$.organization.name", is("Acme Events")))
                .andExpect(jsonPath("$.organization.email", is("admin@acme.com")))
                .andExpect(jsonPath("$.organization.role", is("ORG")))
                .andExpect(jsonPath("$.organization.isActive", is(true)))
                .andReturn();

        JsonNode registerJson = objectMapper.readTree(registerResult.getResponse().getContentAsString());
        String token = registerJson.get("token").asText();

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("admin@acme.com")))
                .andExpect(jsonPath("$.name", is("Acme Events")));

        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email", "admin@acme.com",
                "password", "SecurePass123!"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.organization.email", is("admin@acme.com")));
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name", "First Org",
                "email", "dup@example.com",
                "password", "Password123!"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void deactivatedOrganizationIsRejectedOnLoginAndMe() throws Exception {
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Suspended Org",
                "email", "suspended@example.com",
                "password", "Password123!"
        ));

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andReturn();

        String token = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("token").asText();

        Organization org = organizationRepository.findByEmailIgnoreCase("suspended@example.com")
                .orElseThrow();
        org.setActive(false);
        organizationRepository.save(org);

        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email", "suspended@example.com",
                "password", "Password123!"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", is("Organization account is deactivated")));

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidCredentialsAndMissingTokenAreUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        String badLogin = objectMapper.writeValueAsString(Map.of(
                "email", "nobody@example.com",
                "password", "WrongPass123!"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLogin))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrorsReturnBadRequestWithFieldErrors() throws Exception {
        String invalidRegister = objectMapper.writeValueAsString(Map.of(
                "name", "",
                "email", "not-an-email",
                "password", "short"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRegister))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.email", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.password", notNullValue()));
    }
}
