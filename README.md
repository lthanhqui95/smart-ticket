# SmartTicket

**SmartTicket** là ứng dụng Java 21 và Spring Boot đang được phát triển để giúp đội hỗ trợ phần mềm phân loại yêu cầu và chuyển từng yêu cầu đến đúng bộ phận. Theo thiết kế, AI sẽ đề xuất loại yêu cầu, mức ưu tiên và hướng xử lý để nhân viên xem xét trước khi quyết định.

> **Trạng thái: v0.0.3 — Database Foundation.** Flyway tạo schema và seed danh mục sản phẩm, bộ phận. Spring Data JPA đọc và ghi dữ liệu trên MySQL.

## Phạm vi dự kiến cho V1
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
1. [`docs/PRODUCT.md`](smart-ticket/docs/PRODUCT.md) — WHAT: phạm vi và tiêu chí nghiệm thu.
2. [`docs/BUSINESS_RULES.md`](smart-ticket/docs/BUSINESS_RULES.md) — quy tắc nghiệp vụ.
3. [`docs/ARCHITECTURE.md`](smart-ticket/docs/ARCHITECTURE.md) — HOW: kiến trúc và dữ liệu.
4. [`docs/ROADMAP.md`](smart-ticket/docs/ROADMAP.md) — các mốc triển khai.
5. [`AGENTS.md`](smart-ticket/AGENTS.md) — ràng buộc cho Codex.
6. [`docs/LEARNING.md`](smart-ticket/docs/LEARNING.md) — nhật ký ôn tập.

## Chạy local

Cần JDK 21, Docker Engine và Docker Compose v2. Chạy các lệnh bên dưới bằng Bash tại thư mục chứa `pom.xml`. Maven Wrapper tải Maven 3.9.12 và kiểm tra checksum ở lần chạy đầu.

1. Từ thư mục gốc của repo, vào thư mục ứng dụng và tạo cấu hình máy local.

   ```bash
   cd smart-ticket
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

Smoke test khởi động HTTP server trên cổng ngẫu nhiên và chạy `SELECT 1`. Repository tests kiểm tra seed, đọc ghi entity, unique constraint và khóa ngoại. Spring rollback các thay đổi dữ liệu của repository tests sau mỗi test. Dùng `docker compose -p smart-ticket-test down` để dừng MySQL test.

Sau khi build, dùng cấu hình và MySQL của phần **Chạy local** để chạy `java -jar target/smart-ticket-0.0.3.jar`. Dừng ứng dụng đang chạy bằng Ctrl+C nếu cần dùng lại cùng cổng HTTP.

Dùng `docker compose down` để dừng MySQL và giữ dữ liệu local. MySQL dùng các biến khởi tạo tài khoản khi volume còn trống. Nếu đã có dữ liệu, việc sửa mật khẩu trong `.env` cần đi kèm cập nhật mật khẩu trong MySQL.

Khi làm việc cùng Codex, đọc `smart-ticket/AGENTS.md` và tài liệu liên quan, sau đó lập kế hoạch và chờ duyệt trước mỗi milestone.
