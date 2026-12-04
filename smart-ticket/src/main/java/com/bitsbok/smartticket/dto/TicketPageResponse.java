package com.bitsbok.smartticket.dto;

import java.util.List;

/**
 * Danh sách Ticket trong một trang và thông tin phân trang.
 */
public record TicketPageResponse(List<TicketResponse> content, int page, int size,
                                 long totalElements, int totalPages) {
}
