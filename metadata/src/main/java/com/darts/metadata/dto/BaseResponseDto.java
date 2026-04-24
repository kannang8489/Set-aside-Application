package com.darts.metadata.dto;

/**
 * Base DTO that wraps every API response with a uniform envelope.
 *
 * <p>All REST response bodies should extend or compose this class so that
 * API consumers always receive a consistent top-level structure:
 * <pre>{@code
 * {
 *   "success": true,
 *   "message": "Operation completed successfully.",
 *   "data": { ... }
 * }
 * }</pre>
 *
 * <p>Generic type parameter {@code <T>} is the actual payload type.
 *
 * <p><strong>No intra-project dependencies</strong> — this DTO is part of
 * the foundation layer and must not import anything outside
 * {@code com.darts.metadata}.
 *
 * @param <T> the type of the response payload
 */
public class BaseResponseDto<T> {

    private boolean success;
    private String message;
    private T data;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /** No-arg constructor required for serialisation frameworks. */
    public BaseResponseDto() {
    }

    /**
     * Constructs a response with all fields populated.
     *
     * @param success {@code true} if the operation succeeded
     * @param message human-readable status message
     * @param data    the response payload
     */
    public BaseResponseDto(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // -----------------------------------------------------------------------
    // Static factory helpers
    // -----------------------------------------------------------------------

    /**
     * Creates a successful response wrapping {@code data}.
     *
     * @param data    payload
     * @param message status message
     * @param <T>     payload type
     * @return a populated {@code BaseResponseDto} with {@code success=true}
     */
    public static <T> BaseResponseDto<T> ok(T data, String message) {
        return new BaseResponseDto<>(true, message, data);
    }

    /**
     * Creates a successful response with a default message.
     *
     * @param data payload
     * @param <T>  payload type
     * @return a populated {@code BaseResponseDto} with {@code success=true}
     */
    public static <T> BaseResponseDto<T> ok(T data) {
        return ok(data, "Operation completed successfully.");
    }

    /**
     * Creates a failure response with no data payload.
     *
     * @param message error summary
     * @param <T>     payload type
     * @return a populated {@code BaseResponseDto} with {@code success=false}
     */
    public static <T> BaseResponseDto<T> fail(String message) {
        return new BaseResponseDto<>(false, message, null);
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
