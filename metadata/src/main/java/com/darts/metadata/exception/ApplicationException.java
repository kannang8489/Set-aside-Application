package com.darts.metadata.exception;

/**
 * Base runtime exception for the Set-Aside Application.
 *
 * <p>All domain-specific exceptions should extend this class so that a
 * single {@code catch (ApplicationException e)} block in the web layer can
 * handle all known error conditions uniformly.
 *
 * <p>Each instance carries:
 * <ul>
 *   <li>A machine-readable {@code errorCode} drawn from
 *       {@link com.darts.metadata.constants.ErrorCodes}.</li>
 *   <li>An HTTP status code hint ({@code httpStatus}) so the web layer can
 *       map exceptions to responses without a large if-else chain.</li>
 *   <li>A human-readable {@code message} suitable for API consumers.</li>
 * </ul>
 *
 * <p><strong>No intra-project dependencies</strong> — this class must not
 * import anything outside {@code com.darts.metadata}.
 */
public class ApplicationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Machine-readable error code (see {@link com.darts.metadata.constants.ErrorCodes}). */
    private final String errorCode;

    /**
     * Suggested HTTP status code for this exception.
     * Defaults to 500 (Internal Server Error) unless overridden by a subclass.
     */
    private final int httpStatus;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * Creates an {@code ApplicationException} with a message, error code,
     * and HTTP status.
     *
     * @param message    human-readable description of the error
     * @param errorCode  machine-readable code from {@code ErrorCodes}
     * @param httpStatus suggested HTTP response status code
     */
    public ApplicationException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    /**
     * Creates an {@code ApplicationException} with a message, error code,
     * HTTP status, and an underlying cause.
     *
     * @param message    human-readable description of the error
     * @param errorCode  machine-readable code from {@code ErrorCodes}
     * @param httpStatus suggested HTTP response status code
     * @param cause      the original exception that triggered this one
     */
    public ApplicationException(String message, String errorCode, int httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    /**
     * Convenience constructor that defaults {@code httpStatus} to 500.
     *
     * @param message   human-readable description of the error
     * @param errorCode machine-readable code from {@code ErrorCodes}
     */
    public ApplicationException(String message, String errorCode) {
        this(message, errorCode, 500);
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    /**
     * Returns the machine-readable error code.
     *
     * @return error code string, never {@code null}
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Returns the suggested HTTP status code for this exception.
     *
     * @return HTTP status integer (e.g. 400, 404, 500)
     */
    public int getHttpStatus() {
        return httpStatus;
    }
}
