# ARCHITECTURE — SmartTicket V1

## 1. Nguyên tắc
**Modular monolith nhỏ theo Layered Architecture**, ưu tiên dễ đọc, test và demo. Không hexagonal/clean architecture quá mức, không microservices. Backend và giao diện Thymeleaf trong **một ứng dụng Spring Boot**.

```text
Browser / Thymeleaf
       |
Controller (request validation, DTO)
       |
Service (business rules, transaction)
       |                       \
Repository / Spring Data JPA   AI client / RestClient
       |                       |
MySQL 8                     Mock hoặc Real AI
```

## 2. Công nghệ
Java 21, Spring Boot 3.x, Maven + Maven Wrapper, Spring Web, Spring Validation, Spring Data JPA, Thymeleaf, MySQL driver, Flyway, Spring RestClient, JUnit 5, Mockito, Docker Compose; Bootstrap ở frontend. Không Lombok. Không thêm thư viện AI abstraction ở V1.

## 3. Package đề xuất
```text
com.bitsbok.smartticket
├── config/       # Cấu hình
├── controller/   # REST + web controllers
├── dto/          # Request, response
├── entity/       # JPA entities
├── enums/        # Domain enums
├── exception/    # Exception mapping
├── repository/   # JPA repositories
├── service/      # Use cases
└── ai/           # AI client và DTO kết quả
```
Tạo package khi có code thật; không tạo class placeholder hay mapper layer khi chưa cần.

## 4. Data model (4 bảng)
- `products` (`id`, `name` unique, `description`).
- `departments` (`id`, `name` unique, `description`).
- `tickets` (`id`, `product_id` FK, `department_id` FK nullable, `title`, `description`, `priority`, `status`, `created_at`, `updated_at`).
- `ai_analyses` (`id`, `ticket_id` FK, `category`, `summary`, `suggested_priority`, `suggested_department_id` FK, `suggested_solution`, `created_at`).

Quan hệ: Product 1–N Ticket; Department 1–N Ticket; Ticket 1–N AiAnalysis; Department 1–N AiAnalysis (đề xuất). Không lưu dữ liệu đầu ra AI chưa validate vào bảng phân tích hợp lệ. Flyway quản lý schema và seed danh mục demo; không dùng `ddl-auto=create/update` ở runtime.

## 5. API dự kiến (chốt chi tiết trong v0.0.4)
| Method | Endpoint | Mục đích |
| --- | --- | --- |
| POST | `/api/tickets` | Tạo Ticket |
| GET | `/api/tickets` | Phân trang, tìm kiếm, lọc |
| GET | `/api/tickets/{id}` | Chi tiết |
| PATCH | `/api/tickets/{id}/status` | Chuyển trạng thái |
| PATCH | `/api/tickets/{id}/assignment` | Gán priority và department thủ công |
| POST | `/api/tickets/{id}/analyze` | Phân tích AI |
| POST | `/api/tickets/{id}/confirm-analysis` | Xác nhận/điều chỉnh đề xuất |
| GET | `/api/dashboard/summary` | Thống kê |

REST JSON cho API; Thymeleaf dùng endpoint/controller riêng nếu cần. Không phát triển hai bộ business logic trùng nhau.

## 6. AI integration
- `AiClient` là ranh giới kết nối; hai implementation **Mock** và **HTTP** chỉ tạo khi milestone AI bắt đầu.
- Real AI đọc cấu hình `AI_API_KEY`, model, base URL từ environment/config; không commit secrets.
- Output JSON có cấu trúc: category, summary, suggestedPriority, suggestedDepartment, suggestedSolution. Parse + validate chặt; map department theo danh mục thực.
- Tạo Ticket trong transaction độc lập; Analyze tải dữ liệu → gọi AI ngoài transaction → validate → lưu AiAnalysis trong transaction ngắn. Khi lỗi, Ticket còn nguyên. Không tự xác nhận kết quả.
- Có connect/read timeout, mã lỗi ổn định, log đủ để debug nhưng không lộ payload nhạy cảm.

## 7. Test và môi trường
- Unit test Service và business rules với Mockito, đặc biệt transition status, phân tích AI lỗi, phê duyệt.
- Repository/integration tests có môi trường DB test phù hợp; không phụ thuộc vào dịch vụ AI trả phí.
- Docker Compose chỉ cần MySQL; app chạy local bằng Maven Wrapper. Test/build phải được chạy thực tế ở mỗi milestone, không báo thành công khi chưa chạy.
- `.env` không commit; chỉ có `.env.example` khi bổ sung cấu hình.
