package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.request.ticket.CloseTicketRequest;
import com.undercontroll.application.dto.ticket.TicketDetail;
import com.undercontroll.application.dto.ticket.TicketStatus;
import com.undercontroll.application.dto.ticket.TicketSummary;
import com.undercontroll.application.port.in.ticket.CloseTicketUseCase;
import com.undercontroll.application.port.in.ticket.GetTicketUseCase;
import com.undercontroll.application.port.in.ticket.ListTicketsUseCase;
import com.undercontroll.application.port.in.ticket.RetryTicketNotificationUseCase;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/v1/api/tickets")
@RequiredArgsConstructor
public class TicketAdminController {

    private final ListTicketsUseCase listTickets;
    private final GetTicketUseCase getTicket;
    private final CloseTicketUseCase closeTicket;
    private final RetryTicketNotificationUseCase retryTicketNotification;


    @GetMapping
    public List<TicketSummary> list(@RequestParam(required = false) TicketStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return listTickets.execute(status, page, size);
    }

    @GetMapping("/{id}")
    public TicketDetail detail(@PathVariable UUID id) {
        return getTicket.execute(id);
    }

    @PostMapping("/{id}/close")
    public TicketDetail close(@PathVariable UUID id, @Valid @RequestBody CloseTicketRequest request) {
        return closeTicket.execute(id, request.resolution());
    }

    @PostMapping("/{id}/slack-retry")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void retry(@PathVariable UUID id) {
        retryTicketNotification.execute(id);
    }
}
