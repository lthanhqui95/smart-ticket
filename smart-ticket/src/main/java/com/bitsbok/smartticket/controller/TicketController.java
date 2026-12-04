package com.bitsbok.smartticket.controller;

import com.bitsbok.smartticket.dto.CreateTicketRequest;
import com.bitsbok.smartticket.dto.TicketPageResponse;
import com.bitsbok.smartticket.dto.TicketResponse;
import com.bitsbok.smartticket.dto.UpdateTicketAssignmentRequest;
import com.bitsbok.smartticket.dto.UpdateTicketStatusRequest;
import com.bitsbok.smartticket.enums.TicketPriority;
import com.bitsbok.smartticket.enums.TicketStatus;
import com.bitsbok.smartticket.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Nhận và kiểm tra các yêu cầu HTTP quản lý Ticket.
 */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService tickets;

    public TicketController(TicketService tickets) {
        this.tickets = tickets;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
        TicketResponse ticket = tickets.create(request.productId(), request.title(), request.description());
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}")
                .buildAndExpand(ticket.id()).toUri();
        return ResponseEntity.created(location).body(ticket);
    }

    @GetMapping
    public TicketPageResponse search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) @Positive(message = "Mã sản phẩm phải là số dương.") Long productId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Số trang phải từ 0.") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Kích thước trang phải từ 1.")
            @Max(value = 100, message = "Kích thước trang tối đa là 100.") int size) {
        return tickets.search(q, status, priority, productId, page, size);
    }

    @GetMapping("/{id}")
    public TicketResponse findById(@PathVariable @Positive(message = "Mã Ticket phải là số dương.") long id) {
        return tickets.findById(id);
    }

    @PatchMapping("/{id}/status")
    public TicketResponse changeStatus(@PathVariable @Positive(message = "Mã Ticket phải là số dương.") long id,
                                       @Valid @RequestBody UpdateTicketStatusRequest request) {
        return tickets.changeStatus(id, request.status());
    }

    @PatchMapping("/{id}/assignment")
    public TicketResponse assign(@PathVariable @Positive(message = "Mã Ticket phải là số dương.") long id,
                                 @Valid @RequestBody UpdateTicketAssignmentRequest request) {
        return tickets.assign(id, request.priority(), request.departmentId());
    }
}
