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

## 5. Ticket API v0.0.4

| Method | Endpoint | Mục đích |
| --- | --- | --- |
| POST | `/api/tickets` | Body gồm `productId`, `title`, `description`. Trả `201 Created`, header `Location` và Ticket vừa lưu. |
| GET | `/api/tickets` | Trả `200 OK` với trang Ticket theo tham số bên dưới. |
| GET | `/api/tickets/{id}` | Trả `200 OK` với chi tiết Ticket. |
| PATCH | `/api/tickets/{id}/status` | Body gồm `status`. Trả `200 OK` với Ticket sau khi chuyển trạng thái. |
| PATCH | `/api/tickets/{id}/assignment` | Body gồm cả `priority` và `departmentId`. Trả `200 OK` với Ticket sau khi phân công. |

Ticket JSON gồm `id`, `title`, `description`, `product`, `department`, `status`, `priority`, `createdAt` và `updatedAt`. `product` và `department` có trường `id` và `name`. `department` là `null` khi chưa phân công. Thời điểm dùng chuỗi ISO 8601. Mã bản ghi là số nguyên dương. Các giá trị enum dùng tên như `IN_PROGRESS` và `HIGH`.

Danh sách nhận `q` để tìm chuỗi con trong tiêu đề hoặc mô tả, bỏ khoảng trắng hai đầu và không phân biệt hoa thường. `status`, `priority` và `productId` có thể kết hợp. `page` bắt đầu ở `0`. `size` mặc định `20`, trong khoảng `1–100`. Sắp xếp `createdAt DESC, id DESC`. JSON phân trang gồm `content`, `page`, `size`, `totalElements` và `totalPages`.

Lỗi Ticket API trả JSON gồm `code` và `message`.

| HTTP status | Code | Trường hợp |
| --- | --- | --- |
| `400` | `INVALID_REQUEST` | JSON hoặc tham số không hợp lệ. |
| `400` | `PRODUCT_NOT_FOUND`, `DEPARTMENT_NOT_FOUND` | Mã danh mục không tồn tại. |
| `404` | `TICKET_NOT_FOUND` | Ticket không tồn tại. |
| `409` | `INVALID_STATUS_TRANSITION` | Cặp trạng thái không được phép. |

Các endpoint dự kiến tiếp theo gồm `POST /api/tickets/{id}/analyze` ở v0.0.5, `POST /api/tickets/{id}/confirm-analysis` ở v0.0.6 và `GET /api/dashboard/summary` ở v0.0.7.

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
