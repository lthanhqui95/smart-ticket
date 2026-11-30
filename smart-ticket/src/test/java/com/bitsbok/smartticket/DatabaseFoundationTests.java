package com.bitsbok.smartticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bitsbok.smartticket.entity.AiAnalysis;
import com.bitsbok.smartticket.entity.Department;
import com.bitsbok.smartticket.entity.Product;
import com.bitsbok.smartticket.entity.Ticket;
import com.bitsbok.smartticket.enums.TicketCategory;
import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import com.bitsbok.smartticket.repository.AiAnalysisRepository;
import com.bitsbok.smartticket.repository.DepartmentRepository;
import com.bitsbok.smartticket.repository.ProductRepository;
import com.bitsbok.smartticket.repository.TicketRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Kiểm tra seed, JPA mapping và ràng buộc schema trên MySQL đã chạy Flyway.
 */
@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DatabaseFoundationTests {

    private final ProductRepository products;
    private final DepartmentRepository departments;
    private final TicketRepository tickets;
    private final AiAnalysisRepository analyses;
    private final TestEntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    DatabaseFoundationTests(ProductRepository products, DepartmentRepository departments,
                            TicketRepository tickets, AiAnalysisRepository analyses,
                            TestEntityManager entityManager, JdbcTemplate jdbcTemplate) {
        this.products = products;
        this.departments = departments;
        this.tickets = tickets;
        this.analyses = analyses;
        this.entityManager = entityManager;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    void readsSeededProductsAndDepartments() {
        assertThat(products.findAll()).extracting(Product::getName)
                .contains("Billing", "Customer Portal", "Reporting");
        assertThat(departments.findAll()).extracting(Department::getName)
                .contains("Support", "Engineering", "Operations");
    }

    @Test
    void storesNewTicketAndMultipleAnalysisRecords() {
        Product product = products.findAll().getFirst();
        Department department = departments.findAll().getFirst();
        Ticket ticket = tickets.saveAndFlush(new Ticket(product, "Báo cáo không tải được",
                "Màn hình báo cáo trả lỗi khi người dùng chọn tháng."));

        AiAnalysis first = analyses.save(new AiAnalysis(ticket, TicketCategory.SYSTEM_ERROR,
                "Lỗi tải báo cáo", TicketPriority.HIGH, department, "Kiểm tra log."));
        AiAnalysis second = analyses.saveAndFlush(new AiAnalysis(ticket, TicketCategory.OTHER,
                "Cần thêm thông tin", TicketPriority.LOW, department, "Xác nhận tháng đã chọn."));
        entityManager.clear();

        Ticket storedTicket = tickets.findById(ticket.getId()).orElseThrow();
        assertThat(storedTicket.getProduct().getId()).isEqualTo(product.getId());
        assertThat(storedTicket.getDepartment()).isNull();
        assertThat(storedTicket.getTitle()).isEqualTo("Báo cáo không tải được");
        assertThat(storedTicket.getDescription()).isEqualTo("Màn hình báo cáo trả lỗi khi người dùng chọn tháng.");
        assertThat(storedTicket.getStatus()).isEqualTo(TicketStatus.NEW);
        assertThat(storedTicket.getPriority()).isEqualTo(TicketPriority.MEDIUM);
        assertThat(storedTicket.getCreatedAt()).isNotNull();
        assertThat(storedTicket.getUpdatedAt()).isAfterOrEqualTo(storedTicket.getCreatedAt());

        var history = analyses.findAllById(List.of(first.getId(), second.getId()));
        assertThat(history).hasSize(2).allSatisfy(analysis -> {
            assertThat(analysis.getTicket().getId()).isEqualTo(storedTicket.getId());
            assertThat(analysis.getSuggestedDepartment().getId()).isEqualTo(department.getId());
            assertThat(analysis.getCreatedAt()).isNotNull();
        });
        assertThat(history).extracting(AiAnalysis::getSuggestedPriority)
                .containsExactlyInAnyOrder(TicketPriority.HIGH, TicketPriority.LOW);
        AiAnalysis storedFirst = analyses.findById(first.getId()).orElseThrow();
        assertThat(storedFirst.getCategory()).isEqualTo(TicketCategory.SYSTEM_ERROR);
        assertThat(storedFirst.getSummary()).isEqualTo("Lỗi tải báo cáo");
        assertThat(storedFirst.getSuggestedSolution()).isEqualTo("Kiểm tra log.");
    }

    @Test
    void rejectsDuplicateCatalogNames() {
        assertThatThrownBy(() -> jdbcTemplate.update("INSERT INTO products (name) VALUES (?)", "Billing"))
                .isInstanceOf(DuplicateKeyException.class);
        assertThatThrownBy(() -> jdbcTemplate.update("INSERT INTO departments (name) VALUES (?)", "Support"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void rejectsTicketWithUnknownProduct() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO tickets (product_id, title, description, priority, status, created_at, updated_at)
                VALUES (?, ?, ?, 'MEDIUM', 'NEW', CURRENT_TIMESTAMP(6), CURRENT_TIMESTAMP(6))
                """, -1L, "Lỗi hiển thị", "Màn hình tải dữ liệu thất bại."))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_tickets_product");
    }

    @Test
    void rejectsAnalysisWithUnknownSuggestedDepartment() {
        Product product = products.findAll().getFirst();
        Ticket ticket = tickets.saveAndFlush(new Ticket(product, "Lỗi hiển thị", "Màn hình tải dữ liệu thất bại."));

        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO ai_analyses (ticket_id, category, summary, suggested_priority,
                                         suggested_department_id, suggested_solution, created_at)
                VALUES (?, 'SYSTEM_ERROR', ?, 'HIGH', ?, ?, CURRENT_TIMESTAMP(6))
                """, ticket.getId(), "Lỗi tải dữ liệu", -1L, "Kiểm tra log."))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_ai_analyses_department");
    }
}
