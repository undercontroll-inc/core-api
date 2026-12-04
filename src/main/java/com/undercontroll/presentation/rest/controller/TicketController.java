package com.undercontroll.presentation.rest.controller;

import lombok.extern.slf4j.Slf4j;
import com.undercontroll.presentation.rest.request.ticket.CreateTicketRequest;
import com.undercontroll.application.dto.ticket.TicketReceipt;
import com.undercontroll.application.port.in.ticket.CreateTicketUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class TicketController implements TicketApi {

    private final CreateTicketUseCase createTicket;

    private final MeterRegistry metrics;

    @Override
    public ResponseEntity<TicketReceipt> create(CreateTicketRequest request) {
        var result = metrics.timer("ticket.open.duration").record(() -> createTicket.execute(request.toCommand()));
        if (result.created()) {
            String origin = request.origin() == null ? "MANUAL" : request.origin().name();
            log.atInfo().addKeyValue("event", "ticket.opened").addKeyValue("ticketId", result.receipt().id())
                    .addKeyValue("origin", origin).log("Ticket opened");
            metrics.counter("ticket.opened", "origin", origin).increment();
        }
        return ResponseEntity.status(result.created() ? 201 : 200).body(result.receipt());
    }

}
