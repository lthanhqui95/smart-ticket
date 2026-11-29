# ROADMAP — Milestones SmartTicket

**Quy tắc:** Mỗi milestone = kế hoạch → duyệt → triển khai → test/review → duyệt kết quả. Không tự động làm bước sau. Thời gian chỉ là **ước lượng**, không phải deadline cam kết.

| Version | Mục tiêu | Ước lượng | Acceptance criteria |
| --- | --- | --- | --- |
| **v0.0.1** | Repository Foundation | 0.5h | README, AGENTS, PRODUCT, BUSINESS_RULES, ARCHITECTURE, ROADMAP, LEARNING đầy đủ và nhất quán; chưa có code |
| v0.0.2 | Application Foundation | 1h | Spring Boot khởi động; Maven Wrapper, cấu hình MySQL/Compose; smoke test chạy |
| v0.0.3 | Database Foundation | 1.5h | Flyway tạo 4 bảng + seed, khóa ngoại/index; JPA mapping + repository test |
| v0.0.4 | Ticket Management | 3h | Tạo/chi tiết/danh sách/lọc/chuyển trạng thái/gán thủ công; validation và test |
| v0.0.5 | AI Integration | 3h | Mock/Real AI, parse/validate, timeout/fallback; không mất Ticket; test |
| v0.0.6 | AI Review & Automation | 2h | Duyệt/điều chỉnh kết quả, không tự áp dụng; test nghiệp vụ |
| v0.0.7 | Web UI & Dashboard | 3h | Giao diện tạo/xem/phân tích/duyệt; dashboard lấy từ DB |
| v1.0.0 | Review & Release | 2h | Build/test, seed 30 Tickets, README chạy, đo KPI có chứng cứ, demo |

## V1 Release checklist
- [ ] Đủ 6 nhóm tính năng trong PRODUCT.
- [ ] Luồng Ticket không phụ thuộc AI; AI lỗi vẫn thao tác được.
- [ ] Quy tắc status/priority/department được kiểm thử.
- [ ] Không lộ API key; Mock/Real phân biệt.
- [ ] Test và package thành công; có hướng dẫn chạy local.
- [ ] Demo có dữ liệu giả lập và số liệu được đo, không tự công bố số liệu giả.
- [ ] Có `docs/LEARNING.md` cho từng mốc đã thực hiện.

## Lệnh giao Codex cho milestone tiếp theo
> Đọc `AGENTS.md` và `docs/`. Chỉ lập kế hoạch **v0.0.2 – Application Foundation**, nêu file sẽ đổi, dependency cần thiết, test và acceptance criteria. **Chưa code**, chờ tôi duyệt.
