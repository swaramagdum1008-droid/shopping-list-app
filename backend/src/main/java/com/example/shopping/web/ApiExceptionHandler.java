package com.example.shopping.web;

import com.example.shopping.dto.ApiError;
import com.example.shopping.exception.DuplicateItemException;
import com.example.shopping.exception.EmailSendException;
import com.example.shopping.exception.InvalidOrderException;
import com.example.shopping.exception.ItemNotFoundException;
import com.example.shopping.exception.ShoppingException;
import com.example.shopping.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Turns every error into a JSON response with a suitable status code, for example
 * {@code 409 {"error":"\"Milk\" is already on your list"}}.
 * The web page shows the message to the user.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({ItemNotFoundException.class, UserNotFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(ShoppingException e) {
        return error(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(DuplicateItemException.class)
    public ResponseEntity<ApiError> handleConflict(ShoppingException e) {
        return error(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ApiError> handleBadRequest(ShoppingException e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(EmailSendException.class)
    public ResponseEntity<ApiError> handleEmailFailure(EmailSendException e) {
        log.warn("Email could not be sent", e);
        return error(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    /** A field failed a check such as {@code @NotBlank}; returns the first message. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleInvalidRequest(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("The request is not valid.");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException e) {
        return error(HttpStatus.BAD_REQUEST, "The request body is missing or is not valid JSON.");
    }

    /** A path value has the wrong type, for example {@code /api/items/abc/purchased}. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return error(HttpStatus.BAD_REQUEST, "The value of \"" + e.getName() + "\" is not valid.");
    }

    /** For example, two requests adding the same item at the same moment. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataConflict(DataIntegrityViolationException e) {
        return error(HttpStatus.CONFLICT, "This change conflicts with existing data. Please refresh and try again.");
    }

    /**
     * Anything else. Spring's own errors (unknown address, wrong method, and so on) keep their
     * status code; truly unexpected errors are logged and return 500 without internal details.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception e) {
        if (e instanceof ErrorResponse springError) {
            HttpStatusCode status = springError.getStatusCode();
            String detail = springError.getBody().getDetail();
            return ResponseEntity.status(status)
                    .body(new ApiError(detail != null ? detail : "The request could not be processed."));
        }
        log.error("Unexpected error", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later.");
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiError(message));
    }
}