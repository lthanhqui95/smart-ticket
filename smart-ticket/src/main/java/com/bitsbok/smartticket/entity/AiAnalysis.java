package com.bitsbok.smartticket.entity;

import com.bitsbok.smartticket.enums.TicketCategory;
import com.bitsbok.smartticket.enums.TicketPriority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Lưu một kết quả phân tích đã được kiểm tra để giữ lịch sử đề xuất cho Ticket.
 */
@Entity
@Table(name = "ai_analyses")
public class AiAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 32)
    private TicketCategory category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "suggested_priority", nullable = false, length = 32)
    private TicketPriority suggestedPriority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "suggested_department_id", nullable = false)
    private Department suggestedDepartment;

    @Column(name = "suggested_solution", nullable = false, columnDefinition = "TEXT")
    private String suggestedSolution;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AiAnalysis() {
    }

    /**
     * Tạo bản ghi lịch sử từ kết quả phân tích đã được backend kiểm tra.
     *
     * @param ticket yêu cầu đã lưu và được phân tích
     * @param category loại yêu cầu được đề xuất
     * @param summary tóm tắt nội dung yêu cầu
     * @param suggestedPriority mức ưu tiên được đề xuất
     * @param suggestedDepartment bộ phận hợp lệ được đề xuất
     * @param suggestedSolution hướng xử lý được đề xuất
     */
    public AiAnalysis(Ticket ticket, TicketCategory category, String summary,
                      TicketPriority suggestedPriority, Department suggestedDepartment,
                      String suggestedSolution) {
        this.ticket = ticket;
        this.category = category;
        this.summary = summary;
        this.suggestedPriority = suggestedPriority;
        this.suggestedDepartment = suggestedDepartment;
        this.suggestedSolution = suggestedSolution;
    }

    public Long getId() {
        return id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public String getSummary() {
        return summary;
    }

    public TicketPriority getSuggestedPriority() {
        return suggestedPriority;
    }

    public Department getSuggestedDepartment() {
        return suggestedDepartment;
    }

    public String getSuggestedSolution() {
        return suggestedSolution;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
