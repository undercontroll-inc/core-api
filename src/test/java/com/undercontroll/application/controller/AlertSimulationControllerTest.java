package com.undercontroll.application.controller;

import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.infrastructure.config.SecurityConfig;
import com.undercontroll.presentation.rest.controller.AlertSimulationController;
import java.time.Clock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlertSimulationController.class)
@Import(SecurityConfig.class)
class AlertSimulationControllerTest {
    private static final String URL = "/v1/api/admin/diagnostics/server-error";
    @Autowired MockMvc mvc;
    @MockitoBean TokenGateway tokens;
    @MockitoBean Clock clock;

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    void reportsAnActualInternalServerError() throws Exception {
        mvc.perform(post(URL)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void deniesCustomers() throws Exception {
        mvc.perform(post(URL)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "PASSWORD_CHANGE_REQUIRED")
    void deniesFirstLoginSessions() throws Exception {
        mvc.perform(post(URL)).andExpect(status().isForbidden());
    }

    @Test
    void requiresAuthentication() throws Exception {
        mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    }
}
