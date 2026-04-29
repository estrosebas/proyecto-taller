package com.programa.AutoGuest.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.password=${AUTOGEST_DB_PASSWORD:1234}",
    "autogest.bootstrap.admin.email=admin@autogest.com",
    "autogest.bootstrap.admin.password=AdminTest1234!",
    "autogest.bootstrap.manager.email=manager@autogest.com",
    "autogest.bootstrap.manager.password=StaffTest1234!",
    "autogest.bootstrap.receptionist.email=recepcion@autogest.com",
    "autogest.bootstrap.receptionist.password=StaffTest1234!",
    "autogest.bootstrap.mechanic.email=mecanico@autogest.com",
    "autogest.bootstrap.mechanic.password=StaffTest1234!"
})
@AutoConfigureMockMvc
class SecurityAndPaginationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/roles?page=1&size=1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanReadAdminRoutesWithPagedContract() throws Exception {
        mockMvc.perform(get("/api/roles?page=1&size=1")
                .header(HttpHeaders.AUTHORIZATION, basic("admin@autogest.com", "AdminTest1234!")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(1)));
    }

    @Test
    void managerCannotReadAdminRoutesButCanReadReports() throws Exception {
        mockMvc.perform(get("/api/roles?page=1&size=1")
                .header(HttpHeaders.AUTHORIZATION, basic("manager@autogest.com", "StaffTest1234!")))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/reports/monthly")
                .header(HttpHeaders.AUTHORIZATION, basic("manager@autogest.com", "StaffTest1234!")))
            .andExpect(status().isOk());
    }

    @Test
    void receptionistCanReadCustomersButCannotReadReports() throws Exception {
        mockMvc.perform(get("/api/customers?page=1&size=1")
                .header(HttpHeaders.AUTHORIZATION, basic("recepcion@autogest.com", "StaffTest1234!")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(1));

        mockMvc.perform(get("/api/reports/monthly")
                .header(HttpHeaders.AUTHORIZATION, basic("recepcion@autogest.com", "StaffTest1234!")))
            .andExpect(status().isForbidden());
    }

    @Test
    void mechanicCanReadWorkOrdersButCannotReadCustomers() throws Exception {
        mockMvc.perform(get("/api/work-orders?page=1&size=1")
                .header(HttpHeaders.AUTHORIZATION, basic("mecanico@autogest.com", "StaffTest1234!")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.page").value(1))
            .andExpect(jsonPath("$.size").value(1));

        mockMvc.perform(get("/api/customers?page=1&size=1")
                .header(HttpHeaders.AUTHORIZATION, basic("mecanico@autogest.com", "StaffTest1234!")))
            .andExpect(status().isForbidden());
    }

    private String basic(String username, String password) {
        String token = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }
}
