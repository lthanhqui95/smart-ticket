package com.bitsbok.smartticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bitsbok.smartticket.repository.TicketRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Kiểm tra hợp đồng REST, truy vấn và cập nhật Ticket trên MySQL thật.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TicketApiTests {

    private static final String URL = "/api/tickets";
    private static final long MISSING_ID = Long.MAX_VALUE;

    private final MockMvc mvc;
    private final ObjectMapper json;
    private final JdbcTemplate jdbc;
    private final TicketRepository tickets;
    private final List<Long> createdIds = new ArrayList<>();

    @Autowired
    TicketApiTests(MockMvc mvc, ObjectMapper json, JdbcTemplate jdbc, TicketRepository tickets) {
        this.mvc = mvc;
        this.json = json;
        this.jdbc = jdbc;
        this.tickets = tickets;
    }

    @AfterEach
    void removeCreatedTickets() {
        if (!createdIds.isEmpty()) {
            tickets.deleteAllByIdInBatch(createdIds);
        }
    }

    @Test
    void createsTrimmedTicketAndReturnsItsDetails() throws Exception {
        long productId = productId("Billing");
        var created = postTicket(productId, "  Thanh toán bị lỗi  ", "  Giao dịch dừng ở bước xác nhận.  ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"))
                .andExpect(jsonPath("$.department").value(nullValue()))
                .andExpect(jsonPath("$.createdAt").isString())
                .andExpect(jsonPath("$.updatedAt").isString());
        long id = rememberCreatedTicket(created);
        created.andExpect(header().string("Location", endsWith(URL + "/" + id)));

        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Thanh toán bị lỗi"))
                .andExpect(jsonPath("$.description").value("Giao dịch dừng ở bước xác nhận."))
                .andExpect(jsonPath("$.product.id").value(productId))
                .andExpect(jsonPath("$.product.name").value("Billing"))
                .andExpect(jsonPath("$.department").value(nullValue()));
    }

    @Test
    void rejectsInvalidCreatePayloads() throws Exception {
        long productId = productId("Billing");
        postTicket(productId, "   abcd   ", "Nội dung mô tả hợp lệ.")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").isNotEmpty());
        postTicket(productId, "Tiêu đề hợp lệ", "    ngắn    ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        postTicket(productId, "X".repeat(151), "Nội dung mô tả hợp lệ.")
                .andExpect(status().isBadRequest());
        postTicket(productId, "Tiêu đề hợp lệ", "X".repeat(3001))
                .andExpect(status().isBadRequest());
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"productId": %d.5, "title": "Tiêu đề hợp lệ", "description": "Nội dung mô tả hợp lệ."}
                        """.formatted(productId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsUnknownProductForCreationAndFiltering() throws Exception {
        postTicket(MISSING_ID, "Tiêu đề hợp lệ", "Nội dung mô tả hợp lệ.")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
        mvc.perform(get(URL).param("productId", Long.toString(MISSING_ID)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @Test
    void searchesBothTextFieldsWithCombinedFiltersAndStablePagination() throws Exception {
        String keyword = "ticket-" + UUID.randomUUID();
        String description = "Nội dung mô tả hợp lệ.";
        long billing = productId("Billing");
        long reporting = productId("Reporting");
        long support = departmentId("Support");

        long titleMatch = createTicket(billing, keyword.toUpperCase(Locale.ROOT), description);
        long descriptionMatch = createTicket(billing, "Trùng ở mô tả", description + " " + keyword);
        long olderMatch = createTicket(billing, keyword + " cũ", description);
        long wrongProduct = createTicket(reporting, keyword + " sản phẩm khác", description);
        long wrongStatus = createTicket(billing, keyword + " trạng thái khác", description);
        long wrongPriority = createTicket(billing, keyword + " ưu tiên khác", description);

        for (long id : List.of(titleMatch, descriptionMatch, olderMatch, wrongProduct, wrongPriority)) {
            requestStatus(id, "IN_PROGRESS").andExpect(status().isOk());
        }
        for (long id : List.of(titleMatch, descriptionMatch, olderMatch, wrongProduct, wrongStatus)) {
            requestAssignment(id, "HIGH", support).andExpect(status().isOk());
        }

        jdbc.update("UPDATE tickets SET created_at = '2025-01-02 10:00:00' WHERE id IN (?, ?)",
                titleMatch, descriptionMatch);
        jdbc.update("UPDATE tickets SET created_at = '2025-01-01 10:00:00' WHERE id = ?", olderMatch);

        List<Long> expectedOrder = List.of(descriptionMatch, titleMatch, olderMatch);
        for (int page = 0; page < expectedOrder.size(); page++) {
            mvc.perform(get(URL)
                            .param("q", " " + keyword + " ")
                            .param("status", "IN_PROGRESS")
                            .param("priority", "HIGH")
                            .param("productId", Long.toString(billing))
                            .param("page", Integer.toString(page))
                            .param("size", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.page").value(page))
                    .andExpect(jsonPath("$.size").value(1))
                    .andExpect(jsonPath("$.totalPages").value(3))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].id").value(expectedOrder.get(page)))
                    .andExpect(jsonPath("$.content[0].product.name").value("Billing"))
                    .andExpect(jsonPath("$.content[0].department.name").value("Support"));
        }
    }

    @Test
    void treatsLikeWildcardsAsLiteralSearchText() throws Exception {
        String keyword = "ticket-" + UUID.randomUUID();
        long productId = productId("Billing");
        long literal = createTicket(productId, keyword + "%_!", "Nội dung mô tả hợp lệ.");
        createTicket(productId, keyword + "abc!", "Nội dung mô tả hợp lệ.");

        mvc.perform(get(URL).param("q", keyword + "%_!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(literal));
    }

    @ParameterizedTest
    @CsvSource({
            "status, INVALID",
            "priority, INVALID",
            "productId, 0",
            "page, -1",
            "page, 2147483647",
            "size, 0",
            "size, 101"
    })
    void rejectsInvalidListParameters(String parameter, String value) throws Exception {
        mvc.perform(get(URL).param(parameter, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void updatesStatusAndRejectsIllegalTransition() throws Exception {
        long id = createTicket(productId("Billing"), "Thanh toán bị lỗi", "Giao dịch dừng ở bước xác nhận.");

        for (String next : List.of("IN_PROGRESS", "RESOLVED", "IN_PROGRESS", "RESOLVED", "CLOSED")) {
            requestStatus(id, next)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(next));
        }
        requestStatus(id, "IN_PROGRESS")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATUS_TRANSITION"));
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void assignsPriorityAndDepartmentAndKeepsBothOnRejectedUpdate() throws Exception {
        long id = createTicket(productId("Billing"), "Thanh toán bị lỗi", "Giao dịch dừng ở bước xác nhận.");
        long departmentId = departmentId("Engineering");
        requestAssignment(id, "HIGH", departmentId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.department.id").value(departmentId))
                .andExpect(jsonPath("$.department.name").value("Engineering"));
        requestAssignment(id, "LOW", MISSING_ID)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DEPARTMENT_NOT_FOUND"));
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.department.id").value(departmentId));
    }

    @Test
    void reportsMissingTicketsOnReadAndUpdate() throws Exception {
        mvc.perform(get(URL + "/{id}", MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
        requestStatus(MISSING_ID, "IN_PROGRESS")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
        requestAssignment(MISSING_ID, "HIGH", departmentId("Support"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TICKET_NOT_FOUND"));
    }

    @Test
    void rejectsInvalidUpdatePayloads() throws Exception {
        long id = createTicket(productId("Billing"), "Thanh toán bị lỗi", "Giao dịch dừng ở bước xác nhận.");
        for (String body : List.of("{}", "{\"status\":1}", "{\"status\":\"INVALID\"}")) {
            mvc.perform(patch(URL + "/{id}/status", id).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        }
        mvc.perform(patch(URL + "/{id}/assignment", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(patch(URL + "/{id}/assignment", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"priority": "HIGH", "departmentId": %d.5}
                                """.formatted(departmentId("Engineering"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.priority").value("MEDIUM"));
    }

    @Test
    void serializesCompetingStatusChanges() throws Exception {
        long id = createTicket(productId("Billing"), "Thanh toán bị lỗi", "Giao dịch dừng ở bước xác nhận.");
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var requests = List.of(executor.submit(() -> advance(start, id)), executor.submit(() -> advance(start, id)));
            start.countDown();

            assertThat(List.of(requests.get(0).get(15, TimeUnit.SECONDS), requests.get(1).get(15, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
        }
    }

    private int advance(CountDownLatch start, long id) throws Exception {
        start.await();
        return requestStatus(id, "IN_PROGRESS").andReturn().getResponse().getStatus();
    }

    private long createTicket(long productId, String title, String description) throws Exception {
        return rememberCreatedTicket(postTicket(productId, title, description).andExpect(status().isCreated()));
    }

    private long rememberCreatedTicket(ResultActions result) throws Exception {
        long id = json.readTree(result.andReturn().getResponse().getContentAsByteArray()).required("id").longValue();
        createdIds.add(id);
        return id;
    }

    private ResultActions postTicket(long productId, String title, String description) throws Exception {
        return mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("productId", productId, "title", title, "description", description))));
    }

    private ResultActions requestStatus(long id, String next) throws Exception {
        return mvc.perform(patch(URL + "/{id}/status", id).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("status", next))));
    }

    private ResultActions requestAssignment(long id, String priority, long departmentId) throws Exception {
        return mvc.perform(patch(URL + "/{id}/assignment", id).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("priority", priority, "departmentId", departmentId))));
    }

    private long productId(String name) {
        return jdbc.queryForObject("SELECT id FROM products WHERE name = ?", Long.class, name);
    }

    private long departmentId(String name) {
        return jdbc.queryForObject("SELECT id FROM departments WHERE name = ?", Long.class, name);
    }
}
