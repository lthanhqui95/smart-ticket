package com.bitsbok.smartticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.bitsbok.smartticket.entity.Product;
import com.bitsbok.smartticket.entity.Ticket;
import com.bitsbok.smartticket.enums.TicketStatus;
import com.bitsbok.smartticket.exception.TicketException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Kiểm tra toàn bộ cặp trạng thái có thể yêu cầu trên Ticket.
 */
class TicketStatusTests {

    @ParameterizedTest
    @CsvSource({
            "NEW, NEW, false",
            "NEW, IN_PROGRESS, true",
            "NEW, RESOLVED, false",
            "NEW, CLOSED, false",
            "IN_PROGRESS, NEW, false",
            "IN_PROGRESS, IN_PROGRESS, false",
            "IN_PROGRESS, RESOLVED, true",
            "IN_PROGRESS, CLOSED, false",
            "RESOLVED, NEW, false",
            "RESOLVED, IN_PROGRESS, true",
            "RESOLVED, RESOLVED, false",
            "RESOLVED, CLOSED, true",
            "CLOSED, NEW, false",
            "CLOSED, IN_PROGRESS, false",
            "CLOSED, RESOLVED, false",
            "CLOSED, CLOSED, false"
    })
    void enforcesTransitionRule(TicketStatus current, TicketStatus next, boolean allowed) {
        Ticket ticket = new Ticket(mock(Product.class), "Lỗi hiển thị", "Màn hình tải dữ liệu thất bại.");
        if (current != TicketStatus.NEW) {
            ticket.changeStatus(TicketStatus.IN_PROGRESS);
        }
        if (current == TicketStatus.RESOLVED || current == TicketStatus.CLOSED) {
            ticket.changeStatus(TicketStatus.RESOLVED);
        }
        if (current == TicketStatus.CLOSED) {
            ticket.changeStatus(TicketStatus.CLOSED);
        }

        if (allowed) {
            ticket.changeStatus(next);
            assertThat(ticket.getStatus()).isEqualTo(next);
        } else {
            assertThatThrownBy(() -> ticket.changeStatus(next))
                    .isInstanceOfSatisfying(TicketException.class, exception ->
                            assertThat(exception.getCode()).isEqualTo(TicketException.Code.INVALID_STATUS_TRANSITION));
            assertThat(ticket.getStatus()).isEqualTo(current);
        }
    }
}
