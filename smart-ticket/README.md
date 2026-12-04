# SmartTicket

**SmartTicket** là dự án demo hỗ trợ tiếp nhận, phân loại và xử lý yêu cầu hỗ trợ phần mềm, với AI đưa ra đề xuất để nhân viên kiểm duyệt. Mục tiêu: ôn Java 21 / Spring Boot / MySQL và trình bày năng lực tự động hóa một quy trình thực tế khi phỏng vấn.

> **Trạng thái: v0.0.4 — Ticket Management.** REST API hỗ trợ tạo, xem, tìm kiếm, lọc, chuyển trạng thái và phân công Ticket.

## Phạm vi V1
1. Tạo Ticket.
2. Danh sách, phân trang, tìm kiếm/lọc Ticket.
3. Phân tích nội dung bằng AI (loại, tóm tắt, độ ưu tiên, hướng xử lý, bộ phận đề xuất).
4. Nhân viên duyệt/chỉnh sửa kết quả AI.
5. Cập nhật trạng thái Ticket.
6. Dashboard thống kê theo trạng thái/mức ưu tiên.

Không có login, RBAC, email, microservices, upload PDF, real-time hoặc kiến trúc phức tạp.

## Công nghệ dự kiến
Java 21, Spring Boot 3.x, Spring Data JPA, MySQL 8, Flyway, Thymeleaf + Bootstrap, Spring RestClient, JUnit 5/Mockito, Maven, Docker Compose.

## Tài liệu và thứ tự đọc
1. [`docs/PRODUCT.md`](docs/PRODUCT.md) — WHAT: phạm vi và tiêu chí nghiệm thu.
2. [`docs/BUSINESS_RULES.md`](docs/BUSINESS_RULES.md) — quy tắc nghiệp vụ.
3. [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — HOW: kiến trúc và dữ liệu.
4. [`docs/ROADMAP.md`](docs/ROADMAP.md) — các mốc triển khai.
5. [`AGENTS.md`](AGENTS.md) — ràng buộc cho Codex.
6. [`docs/LEARNING.md`](docs/LEARNING.md) — nhật ký ôn tập.

## Chạy local

Cần JDK 21, Docker Engine và Docker Compose v2. Chạy các lệnh bên dưới bằng Bash tại thư mục chứa `pom.xml`. Maven Wrapper tải Maven 3.9.12 và kiểm tra checksum ở lần chạy đầu.

1. Tạo cấu hình máy local.

   ```bash
   cp .env.example .env
   ```

   Điền hai mật khẩu riêng cho `MYSQL_PASSWORD` và `MYSQL_ROOT_PASSWORD` trong `.env`. Có thể chạy `openssl rand -hex 24` hai lần để tạo giá trị dùng được trong Bash và Docker Compose. Nếu cổng `3306` đã có dịch vụ sử dụng, sửa `MYSQL_PORT` trong `.env` trước khi khởi động MySQL.

2. Khởi động MySQL và nạp biến môi trường cho ứng dụng.

   ```bash
   docker compose up -d --wait
   set -a
   source ./.env
   set +a
   ```

3. Chạy ứng dụng.

   ```bash
   ./mvnw spring-boot:run
   ```

   Ở lần khởi động đầu tiên trên database trống, Flyway chạy hai migration để tạo bốn bảng và seed danh mục demo. Hibernate kiểm tra schema trước khi Spring Boot báo `Started SmartTicketApplication`. Ở các lần sau, Flyway đọc `flyway_schema_history` để xác định migration đã áp dụng.

   HTTP server mặc định dùng cổng `8080`. Có thể đặt `SERVER_PORT=8090` trước lệnh chạy nếu cổng `8080` đang được dùng.

## Gọi Ticket API

Sau khi ứng dụng khởi động, tạo Ticket bằng sản phẩm có `id=1` trong database mới từ Flyway seed.

```bash
api=http://localhost:8080/api/tickets
curl -i -X POST "$api" -H 'Content-Type: application/json' \
  -d '{"productId":1,"title":"Lỗi thanh toán","description":"Giao dịch dừng ở bước xác nhận."}'
```

Lấy `id` từ phản hồi `201 Created` và gán vào `ticket_id`. Các ví dụ kế tiếp dùng bộ phận có `id=2` từ seed.

```bash
ticket_id=1
curl "$api/$ticket_id"
curl -X PATCH "$api/$ticket_id/status" -H 'Content-Type: application/json' \
  -d '{"status":"IN_PROGRESS"}'
curl -X PATCH "$api/$ticket_id/assignment" -H 'Content-Type: application/json' \
  -d '{"priority":"HIGH","departmentId":2}'
curl --get "$api" --data-urlencode 'q=thanh toán' \
  --data 'status=IN_PROGRESS&priority=HIGH&productId=1&page=0&size=20'
```

Xem tham số, trường phản hồi và mã lỗi trong [ARCHITECTURE.md](docs/ARCHITECTURE.md#5-ticket-api-v004).

## Kiểm thử và đóng gói

Từ thư mục chứa `pom.xml` và `.env`, chạy test và build trên MySQL riêng ở cổng `3307`. Compose project `smart-ticket-test` có volume riêng. Nếu cổng này đang được dùng, đổi `MYSQL_PORT` trong đoạn lệnh.

```bash
(
  set -e
  set -a
  source ./.env
  set +a
  export MYSQL_DATABASE=smart_ticket_test
  export MYSQL_PORT=3307
  docker compose -p smart-ticket-test up -d --wait
  ./mvnw test
  ./mvnw package
)
```

Smoke test khởi động HTTP server trên cổng ngẫu nhiên và chạy `SELECT 1`. Repository tests kiểm tra schema và seed. Ticket tests kiểm tra 16 cặp trạng thái, hợp đồng REST, phân trang và cập nhật đồng thời. Dùng `docker compose -p smart-ticket-test down` để dừng MySQL test.

Sau khi build, dùng cấu hình và MySQL của phần **Chạy local** để chạy `java -jar target/smart-ticket-0.0.4.jar`. Dừng ứng dụng đang chạy bằng Ctrl+C nếu cần dùng lại cùng cổng HTTP.

Dùng `docker compose down` để dừng MySQL và giữ dữ liệu local. MySQL dùng các biến khởi tạo tài khoản khi volume còn trống. Nếu đã có dữ liệu, việc sửa mật khẩu trong `.env` cần đi kèm cập nhật mật khẩu trong MySQL.

Khi làm việc cùng Codex, đọc `AGENTS.md` và tài liệu liên quan, sau đó lập kế hoạch và chờ duyệt trước mỗi milestone.
