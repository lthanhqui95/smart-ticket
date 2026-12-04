package com.bitsbok.smartticket.dto;

import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import java.time.Instant;

/**
 * Biểu diễn Ticket trong phản hồi REST.
 */
public record TicketResponse(Long id, String title, String description, CatalogItem product,
                             CatalogItem department, TicketStatus status, TicketPriority priority,
                             Instant createdAt, Instant updatedAt) {

    /**
     * Mã và tên của sản phẩm hoặc bộ phận liên kết với Ticket.
     */
    public record CatalogItem(Long id, String name) {
    }
}
