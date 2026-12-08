package com.mulashift.lead;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import com.mulashift.city.entity.City;
import com.mulashift.city.repository.CityRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.util.JsonPathExpectationsHelper;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LeadFlowIntegrationTest {

    private static final String PASSWORD = "Local-Test-Password-123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CityRepository cityRepository;

    @Test
    void customerCanSaveAndListARequestAndRetryWithoutDuplicates() throws Exception {
        String email = registerCustomer();
        String token = login(email, PASSWORD);
        Long cityId = createCity();
        String key = UUID.randomUUID().toString();
        String body = leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7));

        MvcResult first = createLead(token, key, body);
        String firstBody = first.getResponse().getContentAsString();
        Long createdId = longField(firstBody, "$.id");
        assertThat(stringField(firstBody, "$.status")).isEqualTo("NEW");
        assertThat(stringField(firstBody, "$.requiredVehicleType")).isEqualTo("TEMPO");

        MvcResult retry = createLead(token, key, body);
        assertThat(longField(retry.getResponse().getContentAsString(), "$.id")).isEqualTo(createdId);

        mockMvc.perform(get("/api/v1/leads").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(createdId))
                .andExpect(jsonPath("$[0].status").value("NEW"));
    }

    @Test
    void reusingAnIdempotencyKeyForDifferentDataReturnsConflict() throws Exception {
        String token = login(registerCustomer(), PASSWORD);
        Long cityId = createCity();
        String key = UUID.randomUUID().toString();

        createLead(token, key, leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7)));

        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 190, 900, LocalDate.now().plusDays(7))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
    }

    @Test
    void leadRoutesRequireAnAuthenticatedCustomer() throws Exception {
        Long cityId = createCity();
        mockMvc.perform(post("/api/v1/leads")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7))))
                .andExpect(status().isUnauthorized());

        String vendorToken = login(registerAccount("VENDOR"), PASSWORD);
        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(vendorToken))
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7))))
                .andExpect(status().isForbidden());
    }

    @Test
    void customersCanOnlyReadTheirOwnRequests() throws Exception {
        String ownerToken = login(registerCustomer(), PASSWORD);
        String otherToken = login(registerCustomer(), PASSWORD);
        Long cityId = createCity();

        MvcResult created = createLead(ownerToken, UUID.randomUUID().toString(),
                leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7)));
        Long leadId = longField(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/leads").header("Authorization", bearer(otherToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/leads/{leadId}", leadId)
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LEAD_NOT_FOUND"));
    }

    @Test
    void adminRoutesRejectAnonymousAndCustomerAccounts() throws Exception {
        mockMvc.perform(post("/api/v1/admin/cities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Unauthorized City","state":"Test State"}
                                """))
                .andExpect(status().isUnauthorized());

        String customerToken = login(registerCustomer(), PASSWORD);
        mockMvc.perform(post("/api/v1/admin/cities")
                        .header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Unauthorized City","state":"Test State"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidDatesAndOversizedLoadsDoNotCreateRequests() throws Exception {
        String token = login(registerCustomer(), PASSWORD);
        Long cityId = createCity();

        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_IDEMPOTENCY_KEY"));

        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 180, 900, LocalDate.now().minusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 900, 1000, LocalDate.now().plusDays(7))))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("LOAD_EXCEEDS_CAPACITY"));

        mockMvc.perform(get("/api/v1/leads").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void loginRejectsIncorrectCredentialsWithoutRevealingTheAccount() throws Exception {
        String email = registerCustomer();

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"incorrect-password"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andReturn();
        assertThat(result.getResponse().getContentAsString()).doesNotContain(email);
    }

    @Test
    void inactiveCityCannotBeUsedForANewRequest() throws Exception {
        String token = login(registerCustomer(), PASSWORD);
        City inactiveCity = new City("Inactive Lead City " + UUID.randomUUID(), "Test State");
        inactiveCity.deactivate();
        Long cityId = cityRepository.saveAndFlush(inactiveCity).getId();

        mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadRequest(cityId, 180, 900, LocalDate.now().plusDays(7))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mockMvc.perform(get("/api/v1/leads").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private String registerCustomer() throws Exception {
        return registerAccount("CUSTOMER");
    }

    private String registerAccount(String role) throws Exception {
        String email = "customer-" + UUID.randomUUID() + "@test.local";
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Customer","email":"%s","phone":"9876543210","password":"%s","role":"%s"}
                                """.formatted(email, PASSWORD, role)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath());
        return email;
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        return stringField(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private Long createCity() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return cityRepository.saveAndFlush(new City("Lead City " + suffix, "Test State")).getId();
    }

    private MvcResult createLead(String token, String key, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/leads")
                        .header("Authorization", bearer(token))
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private static String stringField(String json, String path) {
        return new JsonPathExpectationsHelper(path).evaluateJsonPath(json, String.class);
    }

    private static Long longField(String json, String path) {
        return new JsonPathExpectationsHelper(path).evaluateJsonPath(json, Long.class);
    }

    private static String leadRequest(Long cityId, int volumeCft, int weightKg, LocalDate moveDate) {
        return """
                {"cityId":%d,"pickupAddress":"Pickup address","dropAddress":"Drop address",
                 "moveDate":"%s","volumeCft":%d,"weightKg":%d}
                """.formatted(cityId, moveDate, volumeCft, weightKg);
    }
}
