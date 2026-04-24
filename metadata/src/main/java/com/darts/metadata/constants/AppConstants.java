package com.darts.metadata.constants;

/**
 * Global application-wide constants for the Set-Aside Application.
 *
 * <p>All values are {@code public static final} so they can be referenced
 * directly without instantiation.  This class is intentionally final and
 * has a private constructor to prevent instantiation.
 *
 * <p><strong>No intra-project dependencies</strong> — this class must
 * remain dependency-free so that every module can import it safely.
 */
public final class AppConstants {

    // -----------------------------------------------------------------------
    // Application identity
    // -----------------------------------------------------------------------

    /** Human-readable application name used in responses and logs. */
    public static final String APP_NAME = "Set-Aside Application";

    /** Current API version prefix for all REST endpoints. */
    public static final String API_VERSION = "v1";

    /** Root path prefix for all REST endpoints. */
    public static final String API_BASE_PATH = "/api/" + API_VERSION;

    // -----------------------------------------------------------------------
    // Pagination defaults
    // -----------------------------------------------------------------------

    /** Default page number (0-based) used when no page param is supplied. */
    public static final int DEFAULT_PAGE_NUMBER = 0;

    /** Default number of records returned per page. */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /** Maximum number of records allowed in a single page response. */
    public static final int MAX_PAGE_SIZE = 200;

    // -----------------------------------------------------------------------
    // Date / time
    // -----------------------------------------------------------------------

    /** ISO-8601 date-time pattern used for all serialised timestamps. */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    /** ISO-8601 date-only pattern used for date fields. */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    // -----------------------------------------------------------------------
    // Security / HTTP headers
    // -----------------------------------------------------------------------

    /** Standard Authorization header name. */
    public static final String AUTH_HEADER = "Authorization";

    /** Bearer token prefix used in the Authorization header. */
    public static final String BEARER_PREFIX = "Bearer ";

    /** Custom correlation-ID header propagated across service calls. */
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    // -----------------------------------------------------------------------
    // Response metadata keys
    // -----------------------------------------------------------------------

    /** JSON key for the top-level success flag in API responses. */
    public static final String RESPONSE_KEY_SUCCESS = "success";

    /** JSON key for the top-level message in API responses. */
    public static final String RESPONSE_KEY_MESSAGE = "message";

    /** JSON key for the payload data in API responses. */
    public static final String RESPONSE_KEY_DATA = "data";

    /** JSON key for error details in API error responses. */
    public static final String RESPONSE_KEY_ERRORS = "errors";

    // -----------------------------------------------------------------------
    // Set-Aside domain metadata
    // -----------------------------------------------------------------------

    /** Maximum allowed set-aside percentage value (inclusive). */
    public static final double MAX_SET_ASIDE_PERCENTAGE = 100.0;

    /** Minimum allowed set-aside percentage value (inclusive). */
    public static final double MIN_SET_ASIDE_PERCENTAGE = 0.0;

    /** Default currency code used when none is specified. */
    public static final String DEFAULT_CURRENCY = "USD";

    // -----------------------------------------------------------------------
    // Constructor guard
    // -----------------------------------------------------------------------

    private AppConstants() {
        throw new UnsupportedOperationException(
                "AppConstants is a utility class and must not be instantiated.");
    }
}
