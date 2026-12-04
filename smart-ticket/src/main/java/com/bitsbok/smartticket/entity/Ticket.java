package com.bitsbok.smartticket.entity;

import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import com.bitsbok.smartticket.exception.TicketException;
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
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

/**
 * Yêu cầu hỗ trợ của một sản phẩm, có thể được gán cho một bộ phận xử lý.
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 3000)
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 32)
    private TicketPriority priority = TicketPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 32)
    private TicketStatus status = TicketStatus.NEW;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Ticket() {
    }

    /**
     * Khởi tạo yêu cầu mới cho sản phẩm đã tồn tại, với tiêu đề và mô tả đã được kiểm tra.
     * Ticket bắt đầu ở trạng thái NEW, ưu tiên MEDIUM và chưa có bộ phận xử lý.
     *
     * @param product sản phẩm có yêu cầu hỗ trợ
     * @param title tiêu đề yêu cầu
     * @param description mô tả yêu cầu
     */
    public Ticket(Product product, String title, String description) {
        this.product = product;
        this.title = title;
        this.description = description;
    }

    /**
     * Chuyển Ticket sang trạng thái kế tiếp hợp lệ trong luồng xử lý.
     *
     * @param nextStatus trạng thái cần chuyển đến
     * @throws TicketException nếu cặp trạng thái hiện tại và kế tiếp không được phép
     */
    public void changeStatus(TicketStatus nextStatus) {
        boolean allowed = switch (status) {
            case NEW -> nextStatus == TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> nextStatus == TicketStatus.RESOLVED;
            case RESOLVED -> nextStatus == TicketStatus.CLOSED || nextStatus == TicketStatus.IN_PROGRESS;
            case CLOSED -> false;
        };
        if (!allowed) {
            throw new TicketException(TicketException.Code.INVALID_STATUS_TRANSITION,
                    "Không thể chuyển trạng thái từ %s sang %s.".formatted(status, nextStatus));
        }
        status = nextStatus;
    }

    /**
     * Lưu mức ưu tiên và bộ phận đã được xác minh cho việc phân công thủ công.
     *
     * @param priority mức ưu tiên mới
     * @param department bộ phận phụ trách mới
     */
    public void assign(TicketPriority priority, Department department) {
        this.priority = priority;
        this.department = department;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public Department getDepartment() {
        return department;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
