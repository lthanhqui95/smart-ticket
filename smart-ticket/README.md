# SmartTicket

**SmartTicket** là dự án demo hỗ trợ tiếp nhận, phân loại và xử lý yêu cầu hỗ trợ phần mềm, với AI đưa ra đề xuất để nhân viên kiểm duyệt. Mục tiêu: ôn Java 21 / Spring Boot / MySQL và trình bày năng lực tự động hóa một quy trình thực tế khi phỏng vấn.

> **Trạng thái: v0.0.1 — Repository Foundation.** Repository hiện chỉ có đặc tả và quy tắc phát triển, **chưa có ứng dụng chạy được**.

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

## Cách bắt đầu cùng Codex
Dùng prompt: **“Đọc AGENTS.md và docs/. Chỉ lập kế hoạch milestone v0.0.2; liệt kê file, dependency, test, acceptance criteria; chưa sửa code và chờ tôi duyệt.”**

Khi source được triển khai ở v0.0.2, sẽ bổ sung hướng dẫn cấu hình và chạy local vào README. Chưa có API key hay dữ liệu khách hàng thật trong repository.
