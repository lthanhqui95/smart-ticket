# PRODUCT — SmartTicket V1

## 1. Mục tiêu và đối tượng
Ứng dụng demo nội bộ dành cho **nhân viên hỗ trợ kỹ thuật** tiếp nhận yêu cầu từ khách hàng sử dụng nhiều sản phẩm phần mềm. Dùng dữ liệu giả lập; không liên quan hoặc đại diện chính thức cho VNPT.

**Giá trị cần chứng minh:** AI hỗ trợ **phân loại, tóm tắt và đề xuất** để giảm thao tác thủ công; quyền quyết định thuộc nhân viên. Đo lường thời gian và độ chính xác bằng dữ liệu có nhãn, không tuyên bố kết quả chưa kiểm chứng.

## 2. Vai trò và phạm vi
Một vai trò duy nhất: **Support Staff**; chưa có đăng nhập/phân quyền trong V1. Ticket được nhập qua giao diện web bởi nhân viên (đại diện nội dung khách báo).

### US-01 — Tạo Ticket
Nhập sản phẩm từ danh sách có sẵn, mô tả sự cố (bắt buộc), tiêu đề ngắn (bắt buộc). Sau khi lưu, Ticket có ID, status `NEW`, priority mặc định `MEDIUM`, createdAt. Không tự gọi AI lúc tạo để tránh mất Ticket khi AI lỗi.

### US-02 — Xem, tìm kiếm, lọc
Danh sách phân trang, sắp xếp mới nhất; tìm theo tiêu đề/nội dung, lọc status, priority, product; mở chi tiết Ticket.

### US-03 — Phân tích bằng AI
Nhân viên bấm **Analyze** cho Ticket đã lưu; AI trả đề xuất `category`, `summary`, `suggestedPriority`, `suggestedDepartment`, `suggestedSolution`. Kết quả đã validate được lưu để xem lại. AI lỗi vẫn xem/sửa Ticket bình thường.

### US-04 — Xác nhận đề xuất AI
Nhân viên xem đề xuất, chỉnh mức ưu tiên và bộ phận phụ trách, xác nhận hoặc bỏ qua. AI không được tự thay đổi priority, department hoặc status cuối cùng.

### US-05 — Cập nhật trạng thái
Chuyển status theo quy tắc trong `BUSINESS_RULES.md`; không cho chuyển trái phép.

### US-06 — Dashboard
Hiển thị tổng Ticket, số theo trạng thái và mức ưu tiên; truy xuất từ dữ liệu thật trong DB.

## 3. Không làm trong V1
Authentication/RBAC; email/SMS; phân công theo người; SLA; upload/tài liệu scan; vector database/RAG; chatbot; workflow engine; mobile app; multi-tenant; phân tích log; payment; notification thời gian thực.

## 4. Acceptance criteria tổng
- Tạo Ticket hợp lệ, dữ liệu tồn tại sau reload; request sai trả lỗi có ý nghĩa.
- Danh sách có phân trang, tìm kiếm và lọc kết hợp.
- Analyze trả về đề xuất có cấu trúc; response lỗi/timeout/JSON sai không làm mất Ticket.
- Đề xuất không tự ghi đè quyết định của nhân viên; nhân viên có thể xác nhận/điều chỉnh.
- Trạng thái được kiểm soát; dashboard khớp dữ liệu DB.
- Có demo Mock AI (không cần API key) và đường tích hợp Real AI (chỉ dùng khi cấu hình).
- Có test nghiệp vụ, README chạy local và tài liệu ôn tập sau các milestone triển khai.

## 5. Chỉ số demo (phải đo, không tự gán)
- Thời gian phân loại thủ công so với AI + kiểm duyệt (giây/Ticket).
- Accuracy phân loại và gán priority theo bộ dữ liệu giả lập có nhãn.
- Tỷ lệ AI trả dữ liệu hợp lệ và tỷ lệ fallback khi gặp lỗi.
