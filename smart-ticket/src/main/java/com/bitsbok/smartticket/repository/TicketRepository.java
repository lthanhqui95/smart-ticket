package com.bitsbok.smartticket.repository;

import com.bitsbok.smartticket.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Đọc và ghi yêu cầu hỗ trợ.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
