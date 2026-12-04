package com.bitsbok.smartticket.repository;

import com.bitsbok.smartticket.entity.Ticket;
import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Đọc và ghi yêu cầu hỗ trợ.
 */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Override
    @EntityGraph(attributePaths = {"product", "department"})
    Optional<Ticket> findById(Long id);

    @EntityGraph(attributePaths = {"product", "department"})
    @Query("""
            SELECT t FROM Ticket t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:productId IS NULL OR t.product.id = :productId)
              AND (:pattern IS NULL
                   OR LOWER(t.title) LIKE LOWER(:pattern) ESCAPE '!'
                   OR LOWER(t.description) LIKE LOWER(:pattern) ESCAPE '!')
            """)
    Page<Ticket> search(@Param("status") TicketStatus status, @Param("priority") TicketPriority priority,
                        @Param("productId") Long productId, @Param("pattern") String pattern,
                        Pageable pageable);

    /**
     * Khóa bản ghi trong transaction để quyết định cập nhật dựa trên trạng thái mới nhất.
     *
     * @param id mã Ticket
     * @return Ticket được khóa nếu tồn tại
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.id = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") Long id);
}
