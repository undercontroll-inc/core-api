package com.undercontroll.application.controller;

import com.undercontroll.domain.exception.DeliveryStateConflictException;
import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.exception.TicketNotFoundException;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.domain.model.ticket.CreateTicketResult;
import com.undercontroll.domain.model.ticket.TicketReceipt;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.usecase.ticket.CreateTicketUseCase;
import com.undercontroll.domain.usecase.ticket.impl.CloseTicketUseCaseImpl;
import com.undercontroll.domain.usecase.ticket.impl.GetTicketUseCaseImpl;
import com.undercontroll.domain.usecase.ticket.impl.ListTicketsUseCaseImpl;
import com.undercontroll.domain.usecase.ticket.impl.RetryTicketNotificationUseCaseImpl;
import com.undercontroll.infrastructure.config.SecurityConfig;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.*;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.undercontroll.application.controller.impl.TicketAdminController;
import com.undercontroll.application.controller.impl.TicketController;
import com.undercontroll.domain.gateway.TokenGateway;
import com.undercontroll.domain.gateway.CurrentUserIdPort;
import com.undercontroll.domain.repository.TicketRepository;

@WebMvcTest({TicketController.class, TicketAdminController.class})
@Import({SecurityConfig.class, ListTicketsUseCaseImpl.class, GetTicketUseCaseImpl.class, CloseTicketUseCaseImpl.class, RetryTicketNotificationUseCaseImpl.class, SimpleMeterRegistry.class})
class TicketHttpTest {
    @Autowired MockMvc mvc;
    @MockitoBean TokenGateway tokens;
    @MockitoBean TicketRepository ticketGateway;
    @MockitoBean CreateTicketUseCase create;
    @MockitoBean CurrentUserIdPort currentUser;
    @MockitoBean Clock clock;

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    void returnsTicketErrorStatuses() throws Exception {
        UUID id = UUID.randomUUID();
        when(ticketGateway.detail(id)).thenThrow(new TicketNotFoundException("Ticket not found"));
        doThrow(new DeliveryStateConflictException("Delivery is pending")).when(ticketGateway).retry(id);

        mvc.perform(get("/v1/api/tickets/" + id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(TicketNotFoundException.CODE));
        mvc.perform(post("/v1/api/tickets/" + id + "/slack-retry")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(DeliveryStateConflictException.CODE));
        mvc.perform(get("/v1/api/tickets?size=0")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(InvalidTicketException.CODE));
    }

    @Test
    void requiresSession() throws Exception {
        mvc.perform(post("/v1/api/tickets")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void createAndRepeatReturnProtocol() throws Exception {
        var receipt = new TicketReceipt(UUID.randomUUID(), TicketStatus.OPEN, Instant.now());
        when(create.execute(any())).thenReturn(new CreateTicketResult(receipt, true),
                new CreateTicketResult(receipt, false));
        var request = post("/v1/api/tickets").contentType("application/json").content("{\"content\":\"problem\"}");
        mvc.perform(request).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(receipt.id().toString()));
        mvc.perform(request).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(receipt.id().toString()));
        String ticket = "/v1/api/tickets/" + receipt.id();
        mvc.perform(get("/v1/api/tickets")).andExpect(status().isForbidden());
        mvc.perform(get(ticket)).andExpect(status().isForbidden());
        mvc.perform(post(ticket + "/close")).andExpect(status().isForbidden());
        mvc.perform(post(ticket + "/slack-retry")).andExpect(status().isForbidden());
        mvc.perform(post("/v1/api/tickets").contentType("application/json").content("{\"origin\":\"INVALID\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    void invalidPageAndEmptyResolution() throws Exception {
        mvc.perform(get("/v1/api/tickets?size=101")).andExpect(status().isBadRequest());
        mvc.perform(post("/v1/api/tickets/" + UUID.randomUUID() + "/close")
                .contentType("application/json").content("{\"resolution\":\" \"}")).andExpect(status().isBadRequest());
    }
}
