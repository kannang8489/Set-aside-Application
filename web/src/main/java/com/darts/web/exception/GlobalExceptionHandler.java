package com.darts.web.exception;

import com.darts.metadata.constants.ErrorCodes;
import com.darts.metadata.dto.ErrorResponseDto;
import com.darts.metadata.exception.ApplicationException;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler that intercepts all exceptions thrown by
 * {@code @RestController} methods and converts them into a consistent
 * {@link ErrorResponseDto} JSON envelope.
 *
 * <p>Response shape for every error:
 * <pre>{@code
 * {
 *   "success": false,
 *   "errorCode": "RESOURCE_NOT_FOUND",
 *   "message": "SetAsideApplication with id '42' was not found.",
 *   "timestamp": "2024-01-15T10:30:00Z",
 *   "path": "/api/v1/set-aside-applications/42",
 *   "errors": []
 * }
 * }</pre>
 *
 * <p>Exception mapping summary:
 * <ul>
 *   <li>{@link ResourceNotFoundException}          → 404 Not Found</li>
 *   <li>{@link ValidationException}                → 400 Bad Request</li>
 *   <li>{@link ApplicationException}               → varies (httpStatus from exception)</li>
 *   <li>{@link MethodArgumentNotValidException}    → 400 Bad Request</li>
 *   <li>{@link HttpMessageNotReadableException}    → 400 Bad Request</li>
 *   <li>{@link HttpRequestMethodNotSupportedException} → 405 Method Not Allowed</li>
 *   <li>{@link HttpMediaTypeNotSupportedException} → 415 Unsupported Media Type</li>
 *   <li>{@link AccessDeniedException}              → 403 Forbidden</li>
 *   <li>{@link AuthenticationException}            → 401 Unauthorized</li>
 *   <li>{@link Exception}                          → 500 Internal Server Error</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // -----------------------------------------------------------------------
    // Domain exceptions
    // -----------------------------------------------------------------------

    /**
     * Handles {@link ResourceNotFoundException} — maps to HTTP 404.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFound(
            ResourceNotFoundException ex, WebRequest request) {

        log.warn("Resource not found: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ex.getErrorCode(),
                ex.getMessage(),
                extractPath(request));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles {@link ValidationException} — maps to HTTP 400.
     * Field-level errors are included in the {@code errors} array.
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(
            ValidationException ex, WebRequest request) {

        log.warn("Validation failed: {}", ex.getMessage());
        List<String> fieldErrors = ex.getFieldErrors().stream()
                .map(fe -> String.format("Field '%s' (value=%s): %s",
                        fe.getField(), fe.getRejectedValue(), fe.getMessage()))
                .collect(Collectors.toList());

        ErrorResponseDto body = ErrorResponseDto.of(
                ex.getErrorCode(),
                ex.getMessage(),
                extractPath(request),
                fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles any remaining {@link ApplicationException} subclasses.
     * The HTTP status is driven by {@link ApplicationException#getHttpStatus()}.
     */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponseDto> handleApplicationException(
            ApplicationException ex, WebRequest request) {

        log.warn("Application exception [{}]: {}", ex.getErrorCode(), ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ex.getErrorCode(),
                ex.getMessage(),
                extractPath(request));
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    // -----------------------------------------------------------------------
    // Spring MVC validation
    // -----------------------------------------------------------------------

    /**
     * Handles Bean Validation failures from {@code @Valid} / {@code @Validated}
     * annotated controller method parameters — maps to HTTP 400.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, WebRequest request) {

        List<String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> String.format("Field '%s' (value=%s): %s",
                        fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage()))
                .collect(Collectors.toList());

        log.warn("Method argument validation failed: {}", fieldErrors);
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.VALIDATION_FAILED,
                "Request validation failed.",
                extractPath(request),
                fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -----------------------------------------------------------------------
    // HTTP-level exceptions
    // -----------------------------------------------------------------------

    /**
     * Handles malformed / unreadable JSON request bodies — maps to HTTP 400.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleMessageNotReadable(
            HttpMessageNotReadableException ex, WebRequest request) {

        log.warn("Malformed request body: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.MALFORMED_REQUEST,
                "The request body could not be read or parsed.",
                extractPath(request));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles unsupported HTTP methods — maps to HTTP 405.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {

        log.warn("Method not supported: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.METHOD_NOT_ALLOWED,
                ex.getMessage(),
                extractPath(request));
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    /**
     * Handles unsupported media types — maps to HTTP 415.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDto> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, WebRequest request) {

        log.warn("Unsupported media type: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.UNSUPPORTED_MEDIA_TYPE,
                ex.getMessage(),
                extractPath(request));
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(body);
    }

    // -----------------------------------------------------------------------
    // Security exceptions
    // -----------------------------------------------------------------------

    /**
     * Handles Spring Security access-denied conditions — maps to HTTP 403.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(
            AccessDeniedException ex, WebRequest request) {

        log.warn("Access denied: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.ACCESS_DENIED,
                "You do not have permission to perform this action.",
                extractPath(request));
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    /**
     * Handles Spring Security authentication exceptions — maps to HTTP 401.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthentication(
            AuthenticationException ex, WebRequest request) {

        log.warn("Authentication failed: {}", ex.getMessage());
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.UNAUTHORIZED,
                "Authentication is required to access this resource.",
                extractPath(request));
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // -----------------------------------------------------------------------
    // Catch-all
    // -----------------------------------------------------------------------

    /**
     * Catch-all handler for any unhandled exception — maps to HTTP 500.
     * The original exception message is intentionally not surfaced to the
     * client to avoid leaking internal implementation details.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex, WebRequest request) {

        log.error("Unexpected error at path [{}]: {}", extractPath(request), ex.getMessage(), ex);
        ErrorResponseDto body = ErrorResponseDto.of(
                ErrorCodes.INTERNAL_SERVER_ERROR,
                "An unexpected internal error occurred. Please try again later.",
                extractPath(request));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    // -----------------------------------------------------------------------
    // Utility
    // -----------------------------------------------------------------------

    private String extractPath(WebRequest request) {
        // WebRequest.getDescription(false) returns "uri=/api/v1/..."
        String description = request.getDescription(false);
        if (description != null && description.startsWith("uri=")) {
            return description.substring(4);
        }
        return description;
    }
}
