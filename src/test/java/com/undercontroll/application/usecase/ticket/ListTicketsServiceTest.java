package com.undercontroll.application.usecase.ticket;

import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.repository.TicketRepository;
import com.undercontroll.application.dto.ticket.TicketStatus;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ListTicketsServiceTest {
    @Test
    void acceptsLargestSupportedPageSizeAndPreservesStatusFilter() {
        var repository = mock(TicketRepository.class);
        var service = new ListTicketsService(repository);
        assertThat(service.execute(TicketStatus.CLOSED, 2, 100)).isEmpty();
        verify(repository).list(com.undercontroll.domain.model.ticket.TicketStatus.CLOSED, 2, 100);
    }

    @Test
    void rejectsPageOffsetsThatWouldOverflowTheDatabaseQuery() {
        var repository = mock(TicketRepository.class);
        var service = new ListTicketsService(repository);
        assertThatThrownBy(() -> service.execute(null, Integer.MAX_VALUE, 100))
                .isInstanceOf(InvalidTicketException.class).hasMessage("Invalid page or size (1-100)");
        verifyNoInteractions(repository);
    }
}
