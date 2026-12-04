package com.undercontroll.application.controller;

import com.undercontroll.domain.exception.DeliveryStateConflictException;
import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.exception.TicketNotFoundException;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.application.dto.ticket.CreateTicketResult;
import com.undercontroll.application.dto.ticket.TicketReceipt;
import com.undercontroll.application.dto.ticket.TicketStatus;
import com.undercontroll.application.port.in.ticket.CreateTicketUseCase;
import com.undercontroll.application.usecase.ticket.CloseTicketService;
import com.undercontroll.application.usecase.ticket.GetTicketService;
import com.undercontroll.application.usecase.ticket.ListTicketsService;
import com.undercontroll.application.usecase.ticket.RetryTicketNotificationService;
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
import com.undercontroll.presentation.rest.controller.TicketAdminController;
import com.undercontroll.presentation.rest.controller.TicketController;
import com.undercontroll.application.port.out.TokenGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.repository.TicketRepository;

@WebMvcTest({TicketController.class, TicketAdminController.class})
@Import({SecurityConfig.class, ListTicketsService.class, GetTicketService.class, CloseTicketService.class, RetryTicketNotificationService.class, SimpleMeterRegistry.class})
class TicketHttpTest {
    @Autowired MockMvc mvc;
    @MockitoBean TokenGateway tokens;
    @MockitoBean TicketRepository ticketGateway;
    @MockitoBean CreateTicketUseCase create;
    @MockitoBean CurrentUserIdGateway currentUser;
    @MockitoBean Clock clock;

    @Test
    @WithMockUser(roles = "ADMINISTRATOR")
    void adminReadsTicketSnapshotAndFilteredSummaries() throws Exception {
        UUID id = UUID.randomUUID();
        var opened = Instant.parse("2026-01-10T10:30:00Z");
        var origin = com.undercontroll.domain.model.ticket.TicketOrigin.AUTOMATIC;
        var status = com.undercontroll.domain.model.ticket.TicketStatus.OPEN;
        var ticket = Ticket.builder().id(id).userId(8).origin(origin).status(status)
                .content("Report").openedAt(opened).build();
        when(ticketGateway.detail(id)).thenReturn(new com.undercontroll.domain.model.ticket.TicketDetail(ticket, "PENDING"));
        when(ticketGateway.list(status, 0, 20)).thenReturn(java.util.List.of(
                new com.undercontroll.domain.model.ticket.TicketSummary(id, origin, status, opened)));

        mvc.perform(get("/v1/api/tickets/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryStatus").value("PENDING"))
                .andExpect(jsonPath("$.ticket.id").value(id.toString()))
                .andExpect(jsonPath("$.ticket.userId").value(8))
                .andExpect(jsonPath("$.ticket.content").value("Report"));
        mvc.perform(get("/v1/api/tickets").param("status", "OPEN")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].status").value("OPEN"))
                .andExpect(jsonPath("$[0].origin").value("AUTOMATIC"));
    }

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
