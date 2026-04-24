package com.darts.metadata.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Standardised error response DTO returned by the web layer whenever an
 * exception is handled by the global exception handler.
 *
 * <p>Example JSON output:
 * <pre>{@code
 * {
 *   "success": false,
 *   "errorCode": "RESOURCE_NOT_FOUND",
 *   "message": "Application with id '42' was not found.",
 *   "timestamp": "2024-01-15T10:30:00Z",
 *   "path": "/api/v1/applications/42",
 *   "errors": []
 * }
 * }</pre>
 *
 * <p><strong>No intra-project dependencies</strong> — part of the metadata
 * foundation layer.
 */
public class ErrorResponseDto {

    private boolean success = false;
    private String errorCode;
    private String message;
    private String timestamp;
    private String path;
    private List<String> errors;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /** No-arg constructor required for serialisation frameworks. */
    public ErrorResponseDto() {
        this.timestamp = Instant.now().toString();
        this.errors = new ArrayList<>();
    }

    /**
     * Fully parameterised constructor.
     *
     * @param errorCode machine-readable code from {@code ErrorCodes}
     * @param message   human-readable error summary
     * @param path      the request URI that triggered the error
     * @param errors    optional list of fine-grained error details
     */
    public ErrorResponseDto(String errorCode, String message, String path, List<String> errors) {
        this.errorCode = errorCode;
        this.message = message;
        this.path = path;
        this.timestamp = Instant.now().toString();
        this.errors = errors != null
                ? Collections.unmodifiableList(new ArrayList<>(errors))
                : Collections.emptyList();
    }

    // -----------------------------------------------------------------------
    // Static factory
    // -----------------------------------------------------------------------

    /**
     * Creates an {@code ErrorResponseDto} from individual fields.
     *
     * @param errorCode machine-readable code
     * @param message   human-readable summary
     * @param path      request URI
     * @return populated DTO
     */
    public static ErrorResponseDto of(String errorCode, String message, String path) {
        return new ErrorResponseDto(errorCode, message, path, Collections.emptyList());
    }

    /**
     * Creates an {@code ErrorResponseDto} with a list of detail messages.
     *
     * @param errorCode machine-readable code
     * @param message   human-readable summary
     * @param path      request URI
     * @param errors    detail messages
     * @return populated DTO
     */
    public static ErrorResponseDto of(String errorCode, String message, String path,
                                      List<String> errors) {
        return new ErrorResponseDto(errorCode, message, path, errors);
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public boolean isSuccess() {
        return success;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
