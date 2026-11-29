# BUSINESS_RULES — SmartTicket V1

## 1. Định nghĩa
- `TicketStatus`: `NEW`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`.
- `TicketPriority`: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.
- `TicketCategory`: `SYSTEM_ERROR`, `BUSINESS_ERROR`, `FEATURE_REQUEST`, `OTHER`.
- `Product` và `Department`: danh mục dữ liệu do ứng dụng quản lý (V1 seed sẵn để demo), ID hợp lệ phải có trong DB.

## 2. Ticket
- Title: trim, bắt buộc, 5–150 ký tự; description: trim, bắt buộc, 10–3000 ký tự.
- Product phải tồn tại; nếu không, trả lỗi validation/domain rõ ràng.
- Khi tạo: status=`NEW`, priority=`MEDIUM`, department chưa được gán; timestamp do server gán.
- Tạo Ticket **không phụ thuộc AI** và không tự phân tích. Không sửa trực tiếp dữ liệu lịch sử phân tích.

## 3. Trạng thái
Chỉ cho phép: `NEW → IN_PROGRESS`, `IN_PROGRESS → RESOLVED`, `RESOLVED → CLOSED`, `RESOLVED → IN_PROGRESS` (mở lại). Không bỏ qua bước, không chuyển từ `CLOSED`, không chuyển về chính trạng thái hiện tại. Các cập nhật trái phép trả lỗi nghiệp vụ.

## 4. AI và phê duyệt
- AI phân tích **một Ticket đã tồn tại** khi nhân viên chủ động bấm Analyze.
- AI nhận title, description và tên sản phẩm (dữ liệu demo), trả category, summary, suggestedPriority, suggestedDepartment, suggestedSolution.
- Tất cả trường bắt buộc; category/priority đúng enum; suggestedDepartment phải ánh xạ được đến danh mục Department có thật. Không tin dữ liệu AI là chỉ dẫn.
- Nếu kết quả sai/không ánh xạ được: ghi nhận lỗi phân tích, **không áp dụng** đề xuất vào Ticket.
- Mỗi lần phân tích hợp lệ tạo một `AiAnalysis` mới để giữ lịch sử; UI hiển thị bản mới nhất.
- Nhân viên có thể điều chỉnh priority và department trước khi xác nhận. Chỉ khi xác nhận mới cập nhật Ticket; nhân viên có thể bỏ qua đề xuất. Chức năng xác nhận không tự chuyển status.
- Có thể cập nhật priority/department thủ công để tiếp tục vận hành nếu AI lỗi.
- Không giữ DB transaction mở trong lúc gọi dịch vụ AI. Timeout và lỗi của AI phải được trả về một cách kiểm soát; dữ liệu Ticket không thay đổi.

## 5. Tìm kiếm và Dashboard
- Danh sách mặc định `createdAt DESC`, giới hạn page size tối đa 100.
- Bộ lọc status/priority/product chỉ chấp nhận giá trị hợp lệ.
- Dashboard lấy tổng số Ticket và count theo status/priority trong DB; không dùng giá trị hardcoded.

## 6. Bảo mật và trung thực
- Không gửi dữ liệu khách hàng thật, mật khẩu hoặc thông tin cá nhân cho AI.
- API key chỉ lấy từ environment; không log bí mật hay toàn bộ payload nhạy cảm.
- Mock AI phải ghi rõ là giả lập. Số liệu đo lường phải thực nghiệm, không dùng con số giả làm thành quả.
