package com.bitsbok.smartticket.dto;

/**
 * Phản hồi lỗi gồm mã ổn định cho client và thông báo cho người dùng.
 */
public record ApiError(String code, String message) {
}
