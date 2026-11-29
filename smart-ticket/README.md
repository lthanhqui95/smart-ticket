# SmartTicket

**SmartTicket** là dự án demo hỗ trợ tiếp nhận, phân loại và xử lý yêu cầu hỗ trợ phần mềm, với AI đưa ra đề xuất để nhân viên kiểm duyệt. Mục tiêu: ôn Java 21 / Spring Boot / MySQL và trình bày năng lực tự động hóa một quy trình thực tế khi phỏng vấn.

> **Trạng thái: v0.0.2 — Application Foundation.** Spring Boot khởi động được và kết nối MySQL qua Docker Compose. Schema và dữ liệu demo thuộc v0.0.3.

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

   Kiểm tra dòng `Started SmartTicketApplication` trong log. HTTP server mặc định dùng cổng `8080`. Có thể đặt `SERVER_PORT=8090` trước lệnh chạy nếu cổng đó đang được dùng.

## Kiểm thử và đóng gói

Giữ MySQL đang chạy và nạp `.env` trong shell dùng để chạy các lệnh sau. Dừng ứng dụng bằng Ctrl+C trước khi chạy JAR nếu dùng cùng cổng.

```bash
./mvnw test
./mvnw package
java -jar target/smart-ticket-0.0.2.jar
```

Smoke test khởi động HTTP server trên một cổng ngẫu nhiên và chạy `SELECT 1` trên MySQL qua datasource của Spring Boot.

Dùng `docker compose down` để dừng MySQL và giữ dữ liệu local. MySQL dùng các biến khởi tạo tài khoản khi volume còn trống. Nếu đã có dữ liệu, việc sửa mật khẩu trong `.env` cần đi kèm cập nhật mật khẩu trong MySQL.

Khi làm việc cùng Codex, đọc `AGENTS.md` và tài liệu liên quan, sau đó lập kế hoạch và chờ duyệt trước mỗi milestone.
