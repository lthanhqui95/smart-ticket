package com.bitsbok.smartticket.exception;

/**
 * Lỗi nghiệp vụ hoặc tham số truy vấn phát sinh khi xử lý Ticket.
 */
public class TicketException extends RuntimeException {

    /**
     * Các lỗi mà luồng quản lý Ticket có thể trả cho client.
     */
    public enum Code {
        INVALID_REQUEST,
        TICKET_NOT_FOUND,
        PRODUCT_NOT_FOUND,
        DEPARTMENT_NOT_FOUND,
        INVALID_STATUS_TRANSITION
    }

    private final Code code;

    public TicketException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
}
