package com.bitsbok.smartticket.exception;

import com.bitsbok.smartticket.controller.TicketController;
import com.bitsbok.smartticket.dto.ApiError;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Chuyển các lỗi của Ticket API thành phản hồi HTTP nhất quán.
 */
@RestControllerAdvice(assignableTypes = TicketController.class)
public class TicketExceptionHandler {

    @ExceptionHandler(TicketException.class)
    ResponseEntity<ApiError> handleTicketException(TicketException exception) {
        HttpStatus status = switch (exception.getCode()) {
            case TICKET_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case INVALID_STATUS_TRANSITION -> HttpStatus.CONFLICT;
            case INVALID_REQUEST, PRODUCT_NOT_FOUND, DEPARTMENT_NOT_FOUND -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status).body(new ApiError(exception.getCode().name(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handleBodyValidation(MethodArgumentNotValidException exception) {
        String message = exception.getFieldErrors().stream()
                .map(error -> error.getField() + " — " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" "));
        return new ApiError(TicketException.Code.INVALID_REQUEST.name(), message);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handleParameterValidation(HandlerMethodValidationException exception) {
        String message = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(error -> error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(" "));
        return new ApiError(TicketException.Code.INVALID_REQUEST.name(), message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handleWrongParameterType(MethodArgumentTypeMismatchException exception) {
        return new ApiError(TicketException.Code.INVALID_REQUEST.name(),
                "Tham số '%s' không hợp lệ.".formatted(exception.getName()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ApiError handleUnreadableBody() {
        return new ApiError(TicketException.Code.INVALID_REQUEST.name(), "JSON thiếu hoặc sai định dạng.");
    }
}
