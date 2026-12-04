package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.request.ticket.CreateTicketRequest;
import com.undercontroll.application.dto.ticket.TicketReceipt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Ticket", description = "Manage support tickets")
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping(value = "/v1/api/tickets", produces = MediaType.APPLICATION_JSON_VALUE)
public interface TicketApi {

    @PostMapping
    @Operation(summary = "Open a support ticket", description = "Manual reports require content. Automatic reports require content or stackTrace. Reuse clientReportId when retrying an occurrence.")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "200", description = "Previously recorded occurrence")
    ResponseEntity<TicketReceipt> create(
            @Valid @RequestBody CreateTicketRequest request
    );

}
