package com.bitsbok.smartticket.service;

import com.bitsbok.smartticket.dto.TicketPageResponse;
import com.bitsbok.smartticket.dto.TicketResponse;
import com.bitsbok.smartticket.dto.TicketResponse.CatalogItem;
import com.bitsbok.smartticket.entity.Department;
import com.bitsbok.smartticket.entity.Product;
import com.bitsbok.smartticket.entity.Ticket;
import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import com.bitsbok.smartticket.exception.TicketException;
import com.bitsbok.smartticket.exception.TicketException.Code;
import com.bitsbok.smartticket.repository.DepartmentRepository;
import com.bitsbok.smartticket.repository.ProductRepository;
import com.bitsbok.smartticket.repository.TicketRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Điều phối nghiệp vụ và transaction cho các thao tác quản lý Ticket.
 */
@Service
@Transactional(readOnly = true)
public class TicketService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final TicketRepository tickets;
    private final ProductRepository products;
    private final DepartmentRepository departments;

    public TicketService(TicketRepository tickets, ProductRepository products, DepartmentRepository departments) {
        this.tickets = tickets;
        this.products = products;
        this.departments = departments;
    }

    /**
     * Tạo Ticket mới cho sản phẩm hợp lệ và trả bản ghi vừa lưu.
     *
     * @param productId mã sản phẩm
     * @param title tiêu đề đã được kiểm tra
     * @param description mô tả đã được kiểm tra
     * @return dữ liệu Ticket mới
     * @throws TicketException nếu sản phẩm không tồn tại
     */
    @Transactional
    public TicketResponse create(Long productId, String title, String description) {
        Product product = products.findById(productId).orElseThrow(() -> productNotFound(productId));
        return toResponse(tickets.saveAndFlush(new Ticket(product, title, description)));
    }

    /**
     * Đọc chi tiết Ticket cùng sản phẩm và bộ phận đã được gán.
     *
     * @param id mã Ticket
     * @return dữ liệu Ticket hiện tại
     * @throws TicketException nếu Ticket không tồn tại
     */
    public TicketResponse findById(long id) {
        return tickets.findById(id).map(TicketService::toResponse).orElseThrow(() -> ticketNotFound(id));
    }

    /**
     * Tìm Ticket theo nội dung và kết hợp các bộ lọc được cung cấp.
     *
     * @param query từ khóa trong tiêu đề hoặc mô tả
     * @param status trạng thái cần lọc
     * @param priority mức ưu tiên cần lọc
     * @param productId mã sản phẩm cần lọc
     * @param page trang cần lấy, bắt đầu từ 0
     * @param size số bản ghi tối đa của trang
     * @return trang Ticket theo thứ tự mới nhất trước
     * @throws TicketException nếu sản phẩm không tồn tại hoặc vị trí trang vượt giới hạn truy vấn
     */
    public TicketPageResponse search(String query, TicketStatus status, TicketPriority priority,
                                     Long productId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, NEWEST_FIRST);
        if (pageable.getOffset() > Integer.MAX_VALUE) {
            throw new TicketException(Code.INVALID_REQUEST, "Vị trí trang vượt quá giới hạn truy vấn.");
        }
        if (productId != null && !products.existsById(productId)) {
            throw productNotFound(productId);
        }
        Page<TicketResponse> results = tickets.search(status, priority, productId, likePattern(query), pageable)
                .map(TicketService::toResponse);
        return new TicketPageResponse(results.getContent(), results.getNumber(), results.getSize(),
                results.getTotalElements(), results.getTotalPages());
    }

    /**
     * Chuyển trạng thái của Ticket trong một transaction có khóa ghi.
     *
     * @param id mã Ticket
     * @param status trạng thái đích
     * @return Ticket sau khi cập nhật
     * @throws TicketException nếu Ticket không tồn tại hoặc cặp trạng thái không hợp lệ
     */
    @Transactional
    public TicketResponse changeStatus(long id, TicketStatus status) {
        Ticket ticket = tickets.findByIdForUpdate(id).orElseThrow(() -> ticketNotFound(id));
        ticket.changeStatus(status);
        tickets.flush();
        return toResponse(ticket);
    }

    /**
     * Gán mức ưu tiên và bộ phận trong cùng transaction.
     *
     * @param id mã Ticket
     * @param priority mức ưu tiên mới
     * @param departmentId mã bộ phận mới
     * @return Ticket sau khi phân công
     * @throws TicketException nếu Ticket hoặc bộ phận không tồn tại
     */
    @Transactional
    public TicketResponse assign(long id, TicketPriority priority, long departmentId) {
        Ticket ticket = tickets.findByIdForUpdate(id).orElseThrow(() -> ticketNotFound(id));
        Department department = departments.findById(departmentId).orElseThrow(() ->
                new TicketException(Code.DEPARTMENT_NOT_FOUND, "Không tìm thấy bộ phận %d.".formatted(departmentId)));
        ticket.assign(priority, department);
        tickets.flush();
        return toResponse(ticket);
    }

    private static String likePattern(String query) {
        if (query == null || query.isBlank()) {
            return null;
        }
        String escaped = query.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    private static TicketResponse toResponse(Ticket ticket) {
        Product product = ticket.getProduct();
        Department department = ticket.getDepartment();
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(),
                new CatalogItem(product.getId(), product.getName()),
                department == null ? null : new CatalogItem(department.getId(), department.getName()),
                ticket.getStatus(), ticket.getPriority(), ticket.getCreatedAt(), ticket.getUpdatedAt());
    }

    private static TicketException productNotFound(long id) {
        return new TicketException(Code.PRODUCT_NOT_FOUND, "Không tìm thấy sản phẩm %d.".formatted(id));
    }

    private static TicketException ticketNotFound(long id) {
        return new TicketException(Code.TICKET_NOT_FOUND, "Không tìm thấy Ticket %d.".formatted(id));
    }
}
