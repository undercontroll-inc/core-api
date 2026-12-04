package com.undercontroll.presentation.rest.request.ticket;

import com.undercontroll.application.dto.ticket.CreateTicketCommand;
import com.undercontroll.application.dto.ticket.TicketOrigin;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreateTicketRequest(
        @Size(max = 4000) String content,
        @Size(max = 255) String screenOpened,
        @Size(max = 255) String os,
        @Size(max = 255) String deviceModel,
        @Size(max = 255) String appVersion,
        @Size(max = 16000) String stackTrace,
        TicketOrigin origin,
        UUID clientReportId
) {
    public CreateTicketCommand toCommand() {
        return new CreateTicketCommand(content, screenOpened, os, deviceModel, appVersion, stackTrace, origin, clientReportId);
    }
}
