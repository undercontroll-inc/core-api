package com.undercontroll.presentation.rest.mapper;

import com.undercontroll.presentation.rest.response.storage.UploadTicketDto;
import com.undercontroll.application.dto.storage.UploadTicket;
import org.springframework.stereotype.Component;

@Component
public class UploadDtoMapper {

    public UploadTicketDto toDto(UploadTicket ticket) {
        return new UploadTicketDto(ticket.uploadId(), ticket.upload().url(), ticket.upload().method(),
                ticket.upload().headers(), ticket.upload().expiresAt());
    }
}
