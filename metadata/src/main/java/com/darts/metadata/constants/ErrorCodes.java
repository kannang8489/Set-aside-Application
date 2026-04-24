package com.darts.metadata.constants;

/**
 * Centralised error-code registry for the Set-Aside Application.
 *
 * <p>Each constant is a unique, human-readable string that is included in
 * {@link com.darts.metadata.dto.ErrorResponseDto} payloads so API consumers
 * can perform reliable programmatic error handling without parsing message
 * strings.
 *
 * <p>Naming convention: {@code <DOMAIN>_<CONDITION>}<br>
 * Example: {@code RESOURCE_NOT_FOUND}, {@code VALIDATION_FAILED}.
 *
 * <p><strong>No intra-project dependencies</strong> — must stay
 * dependency-free to avoid circular references.
 */
public final class ErrorCodes {

    // -----------------------------------------------------------------------
    // Generic / cross-cutting
    // -----------------------------------------------------------------------

    /** A requested resource could not be located. */
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";

    /** One or more request fields failed validation. */
    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";

    /** The caller does not have permission to perform the operation. */
    public static final String ACCESS_DENIED = "ACCESS_DENIED";

    /** The caller is not authenticated. */
    public static final String UNAUTHORIZED = "UNAUTHORIZED";

    /** An unexpected internal error occurred. */
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

    /** The request payload could not be parsed or is malformed. */
    public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";

    /** The requested HTTP method is not supported on this endpoint. */
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";

    /** The requested media type is not supported. */
    public static final String UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";

    /** A duplicate resource already exists. */
    public static final String DUPLICATE_RESOURCE = "DUPLICATE_RESOURCE";

    /** A required dependent resource is missing. */
    public static final String DEPENDENCY_NOT_FOUND = "DEPENDENCY_NOT_FOUND";

    // -----------------------------------------------------------------------
    // Set-Aside domain
    // -----------------------------------------------------------------------

    /** The set-aside percentage is outside the allowed range. */
    public static final String INVALID_SET_ASIDE_PERCENTAGE = "INVALID_SET_ASIDE_PERCENTAGE";

    /** The application status transition is not permitted. */
    public static final String INVALID_STATUS_TRANSITION = "INVALID_STATUS_TRANSITION";

    /** The set-aside application has already been submitted. */
    public static final String APPLICATION_ALREADY_SUBMITTED = "APPLICATION_ALREADY_SUBMITTED";

    /** The set-aside application has been closed and cannot be modified. */
    public static final String APPLICATION_CLOSED = "APPLICATION_CLOSED";

    /** The fiscal year provided is invalid or out of range. */
    public static final String INVALID_FISCAL_YEAR = "INVALID_FISCAL_YEAR";

    /** The requested allocation exceeds the available balance. */
    public static final String INSUFFICIENT_BALANCE = "INSUFFICIENT_BALANCE";

    // -----------------------------------------------------------------------
    // Constructor guard
    // -----------------------------------------------------------------------

    private ErrorCodes() {
        throw new UnsupportedOperationException(
                "ErrorCodes is a utility class and must not be instantiated.");
    }
}
