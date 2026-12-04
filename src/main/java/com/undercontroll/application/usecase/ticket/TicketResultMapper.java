package com.undercontroll.application.usecase.ticket;

import com.undercontroll.application.dto.ticket.*;

final class TicketResultMapper {
    private TicketResultMapper() {}

    static CreateTicketResult created(com.undercontroll.domain.model.ticket.CreateTicketResult result) {
        var source = result.receipt();
        var receipt = new TicketReceipt(source.id(), status(source.status()), source.openedAt());
        return new CreateTicketResult(receipt, result.created());
    }

    static TicketSummary summary(com.undercontroll.domain.model.ticket.TicketSummary source) {
        return new TicketSummary(source.id(), origin(source.origin()), status(source.status()), source.openedAt());
    }

    static TicketDetail detail(com.undercontroll.domain.model.ticket.TicketDetail source) {
        var ticket = source.ticket();
        var snapshot = new Ticket(
                ticket.getId(),
                ticket.getClientReportId(),
                origin(ticket.getOrigin()),
                status(ticket.getStatus()),
                ticket.getClosedBy(),
                ticket.getResolution(),
                ticket.getUserId(),
                ticket.getUserPhone(),
                ticket.getUserEmail(),
                ticket.getContent(),
                ticket.getScreenOpened(),
                ticket.getOs(),
                ticket.getDeviceModel(),
                ticket.getAppVersion(),
                ticket.getStackTrace(),
                ticket.getOpenedAt(),
                ticket.getClosedAt());
        return new TicketDetail(snapshot, source.deliveryStatus());
    }

    private static TicketStatus status(com.undercontroll.domain.model.ticket.TicketStatus status) {
        return status == null ? null : TicketStatus.valueOf(status.name());
    }

    private static TicketOrigin origin(com.undercontroll.domain.model.ticket.TicketOrigin origin) {
        return origin == null ? null : TicketOrigin.valueOf(origin.name());
    }
}
