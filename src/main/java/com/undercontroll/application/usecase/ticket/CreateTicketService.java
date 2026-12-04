package com.undercontroll.application.usecase.ticket;

import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.model.Ticket;
import com.undercontroll.application.dto.ticket.CreateTicketCommand;
import com.undercontroll.application.dto.ticket.CreateTicketResult;
import com.undercontroll.domain.model.ticket.TicketOrigin;
import com.undercontroll.domain.model.ticket.TicketStatus;
import com.undercontroll.domain.service.text.TextNormalization;
import com.undercontroll.application.port.in.ticket.CreateTicketUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.domain.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CreateTicketService implements CreateTicketUseCase {

    private final TicketRepository ticketGateway;
    private final UserRepository userGateway;
    private final CurrentUserIdGateway currentUserIdPort;
    private final Clock clock;

    @Override
    public CreateTicketResult execute(CreateTicketCommand command) {
        var userId = currentUserIdPort.require();

        if (command.clientReportId() != null) {
            var existing = ticketGateway.existing(userId, command.clientReportId());
            if (existing.isPresent()) return TicketResultMapper.created(existing.get());
        }

        var origin = command.origin() == null ? TicketOrigin.MANUAL : TicketOrigin.valueOf(command.origin().name());

        String content = command.content();

        String trace = command.stackTrace();

        if (content == null && (origin == TicketOrigin.MANUAL || trace == null)) {
            throw new InvalidTicketException("Provide a description or, for automatic reports, a diagnostic");
        }

        var user = userGateway.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));

        if (TextNormalization.firstNonBlank(user.getEmail(), user.getPhone()) == null) {
            throw new InvalidTicketException("Update your profile with a phone number or email before reporting");
        }

        return TicketResultMapper.created(ticketGateway.open(Ticket.builder().id(UUID.randomUUID()).clientReportId(command.clientReportId())
                .origin(origin).status(TicketStatus.OPEN).openedAt(clock.instant().truncatedTo(ChronoUnit.MICROS)).userId(userId)
                .userEmail(user.getEmail()).userPhone(user.getPhone()).os(command.os())
                .appVersion(command.appVersion()).deviceModel(command.deviceModel())
                .screenOpened(command.screenOpened()).content(content).stackTrace(trace).build()));
    }

}
