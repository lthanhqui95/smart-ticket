package com.bitsbok.smartticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu đầu vào để tạo Ticket với nội dung đã bỏ khoảng trắng hai đầu.
 */
public record CreateTicketRequest(
        @NotNull(message = "Cần chọn sản phẩm.")
        @Positive(message = "Mã sản phẩm phải là số dương.")
        Long productId,
        @NotBlank(message = "Tiêu đề là bắt buộc.")
        @Size(min = 5, max = 150, message = "Tiêu đề phải dài từ 5 đến 150 ký tự.")
        String title,
        @NotBlank(message = "Mô tả là bắt buộc.")
        @Size(min = 10, max = 3000, message = "Mô tả phải dài từ 10 đến 3000 ký tự.")
        String description) {

    public CreateTicketRequest {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
    }
}
