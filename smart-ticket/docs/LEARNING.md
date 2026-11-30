# LEARNING — Nhật ký ôn tập SmartTicket

**Nguyên tắc:** Chỉ ghi kiến thức thực sự có trong source vừa triển khai. Không tự khẳng định đã học xong hay đã chạy test khi chưa thực hiện.

## v0.0.1 — Repository Foundation
- Mục tiêu: làm rõ yêu cầu trước khi coding; ranh giới giữa sản phẩm, quy tắc nghiệp vụ, kiến trúc và quy trình agent.
- Kiến thức: Specification-Driven Development (phát triển dựa trên đặc tả), Acceptance Criteria (tiêu chí nghiệm thu), Definition of Done (định nghĩa hoàn thành).
- Chưa có source code, chưa có test/build.

## v0.0.2 — Application Foundation

**Code/file chính.** `SmartTicketApplication.java` là entry point. `pom.xml` ghim Spring Boot 3.5.16 và Java 21. `compose.yaml` chạy MySQL 8.4 và kiểm tra kết nối bằng tài khoản ứng dụng. Maven Wrapper tải Maven 3.9.12 và xác minh SHA-256.

**Luồng xử lý (Feynman).** Docker Compose khởi động MySQL rồi đợi đến khi tài khoản ứng dụng chạy được `SELECT 1`. Spring Boot đọc cấu hình kết nối từ biến môi trường và khởi động Tomcat. Trong smoke test, `JdbcTemplate` lấy kết nối từ datasource để gửi cùng truy vấn tới MySQL.

**Java.** JVM gọi `main` để truyền tham số dòng lệnh vào `SpringApplication.run`. Maven biên dịch ứng dụng cho Java 21 và Spring Boot Maven Plugin đóng gói các dependency kèm executable JAR.

**Spring Boot.** `@SpringBootApplication` bật component scanning và auto-configuration. JDBC starter cùng các thuộc tính `spring.datasource` cho phép Spring Boot cấu hình HikariCP và `JdbcTemplate`.

**SQL/JPA.** `SELECT 1` xác minh rằng MySQL chấp nhận kết nối và thực thi SQL qua JDBC mà không cần bảng. Schema và JPA mapping được lên kế hoạch cho v0.0.3.

**Vì sao chọn thiết kế này.** Cổng HTTP ngẫu nhiên giúp smoke test chạy kể cả khi cổng mặc định đã bận. Tài khoản ứng dụng có cấu hình riêng với tài khoản root và mật khẩu lấy từ môi trường.

**Lỗi gặp và cách xử lý.** Trong kiểm tra cấu hình thiếu, Compose dừng và chỉ rõ `MYSQL_PASSWORD` cần được đặt. README hướng dẫn điền cả hai mật khẩu trước khi chạy Compose và nạp `.env` cho các lệnh Maven.

**Test đã chạy và kết quả.** Compose báo MySQL `healthy`. Cả `./mvnw test` và `./mvnw package` đều thành công, mỗi lệnh chạy một smoke test và test đó đã pass. Ứng dụng khởi động bằng cả `./mvnw spring-boot:run` và executable JAR. JVM phát cảnh báo khi Mockito nạp Java agent trong lúc chạy test trên JDK 21.

**Câu hỏi phỏng vấn (3–5).**
1. Maven Wrapper giúp đồng nhất phiên bản Maven giữa các máy như thế nào?
2. Vì sao dùng tài khoản ứng dụng trong health check của MySQL?
3. `@SpringBootTest(webEnvironment = RANDOM_PORT)` kiểm tra startup theo cách nào?
4. Spring Boot lấy thông tin kết nối để cấu hình datasource từ đâu?

## v0.0.3 — Database Foundation

**Code/file chính.** `V1__create_schema.sql` tạo bốn bảng cùng khóa ngoại, unique constraint và index. `V2__seed_reference_data.sql` thêm ba sản phẩm và ba bộ phận demo. Các package `entity` và `repository` ánh xạ schema sang Spring Data JPA.

**Luồng xử lý (Feynman).** Khi ứng dụng kết nối MySQL, Flyway đọc lịch sử migration và chỉ chạy các phiên bản còn thiếu. Hibernate kiểm tra mapping với schema đã tạo. Repository dùng mapping đó để lưu và đọc Ticket cùng các bản phân tích liên quan.

**Java.** Ticket mới khởi tạo với `NEW` và `MEDIUM`. Mapping lưu enum theo tên. `Instant` biểu diễn thời điểm tạo và cập nhật do Hibernate gán khi ghi dữ liệu.

**Spring Boot.** Spring Boot khởi tạo Flyway trước Hibernate. `ddl-auto=validate` giúp phát hiện khác biệt giữa entity và schema khi khởi động. `@DataJpaTest` chạy repository tests trên datasource MySQL được cấu hình và rollback thay đổi dữ liệu sau từng test.

**SQL/JPA.** Khóa ngoại yêu cầu mỗi Ticket thuộc một sản phẩm và mỗi bản phân tích đề xuất một bộ phận hợp lệ. Cột `department_id` của Ticket có thể để trống khi chưa phân công. Index `(ticket_id, created_at, id)` hỗ trợ tra lịch sử phân tích theo Ticket và thời điểm.

**Vì sao chọn thiết kế này.** Quan hệ `ManyToOne` một chiều giúp đọc trực tiếp thực thể liên quan từ bản ghi có khóa ngoại. Mỗi lần phân tích tạo một bản ghi riêng, nên cùng một Ticket có thể giữ nhiều đề xuất mà vẫn giữ trạng thái và mức ưu tiên hiện tại.

**Lỗi gặp và cách xử lý.** Bước kiểm tra SQL thủ công ban đầu dừng trước khi chạy Maven. Chạy script kiểm tra từ file và chuyển hướng stdin của `docker compose exec -T` giúp tách luồng nhập của Docker khỏi script.

**Test đã chạy và kết quả.** Flyway áp dụng V1 và V2 trên MySQL 8.4.13 có schema trống. `./mvnw clean test` và `./mvnw package` đều pass sáu test, gồm một smoke test và năm repository tests. Executable JAR khởi động hai lần trên cùng database. Hai migration, ba sản phẩm và ba bộ phận giữ nguyên, và dữ liệu nghiệp vụ do test tạo được rollback.

**Câu hỏi phỏng vấn.**
1. Flyway dùng `flyway_schema_history` để xác định migration cần chạy như thế nào?
2. Vì sao vẫn cần khóa ngoại khi entity đã khai báo quan hệ `ManyToOne`?
3. Lưu enum theo tên ảnh hưởng thế nào khi đổi tên một hằng enum?
4. Vì sao gọi `flush` và `clear` trước khi kiểm tra dữ liệu vừa lưu?

## Mẫu ghi sau mỗi milestone
### vX.Y.Z — Tên milestone
**Code/file chính:** ...

**Luồng xử lý (Feynman, giải thích bằng ngôn ngữ đơn giản):** ...

**Java:** ...

**Spring Boot:** ...

**SQL/JPA:** ...

**Vì sao chọn thiết kế này:** ...

**Lỗi gặp và cách xử lý:** ...

**Test đã chạy và kết quả:** ...

**Câu hỏi phỏng vấn (3–5):**
1. ...
2. ...
3. ...
