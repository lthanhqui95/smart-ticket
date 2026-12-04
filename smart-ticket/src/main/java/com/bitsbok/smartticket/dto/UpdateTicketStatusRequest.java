package com.bitsbok.smartticket.dto;

import com.bitsbok.smartticket.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Trạng thái đích được yêu cầu cho một Ticket.
 */
public record UpdateTicketStatusRequest(
        @NotNull(message = "Cần chọn trạng thái.")
        TicketStatus status) {
}
