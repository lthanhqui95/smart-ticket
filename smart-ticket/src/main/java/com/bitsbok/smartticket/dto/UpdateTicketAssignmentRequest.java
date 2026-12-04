package com.bitsbok.smartticket.dto;

import com.bitsbok.smartticket.enums.TicketPriority;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Mức ưu tiên và bộ phận cần gán thủ công cho Ticket.
 */
public record UpdateTicketAssignmentRequest(
        @NotNull(message = "Cần chọn mức ưu tiên.")
        TicketPriority priority,
        @NotNull(message = "Cần chọn bộ phận.")
        @Positive(message = "Mã bộ phận phải là số dương.")
        Long departmentId) {
}
