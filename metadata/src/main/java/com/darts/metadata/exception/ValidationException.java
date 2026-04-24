package com.darts.metadata.exception;

import com.darts.metadata.constants.ErrorCodes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thrown when one or more request fields fail business-rule or format
 * validation.
 *
 * <p>Maps to HTTP 400 Bad Request.
 *
 * <p>Carries an optional list of field-level {@link FieldError} records so
 * the web layer can surface fine-grained validation feedback to clients
 * without coupling the core/metadata layer to any web framework types.
 */
public class ValidationException extends ApplicationException {

    private static final long serialVersionUID = 1L;

    /** Ordered list of individual field-level errors. */
    private final List<FieldError> fieldErrors;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * Creates a {@code ValidationException} with a summary message and a
     * list of field-level errors.
     *
     * @param message     summary description
     * @param fieldErrors individual field violations
     */
    public ValidationException(String message, String errorCode, List<FieldError> fieldErrors) {
        super(message, errorCode, 400);
        this.fieldErrors = fieldErrors != null
                ? Collections.unmodifiableList(new ArrayList<>(fieldErrors))
                : Collections.emptyList();
    }

    public ValidationException(String message, List<FieldError> fieldErrors) {
        this(message, ErrorCodes.VALIDATION_FAILED, fieldErrors);
    }

    /**
     * Creates a {@code ValidationException} with a summary message and no
     * individual field errors.
     *
     * @param message summary description
     */
    public ValidationException(String message) {
        this(message, Collections.emptyList());
    }

    /**
     * Returns the (possibly empty) list of field-level errors.
     *
     * @return immutable list of {@link FieldError} instances
     */
    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }

    // -----------------------------------------------------------------------
    // Nested value type
    // -----------------------------------------------------------------------

    /**
     * Captures a single field-level validation failure.
     *
     * <p>Intentionally kept as a simple POJO / record-like class so it
     * carries no framework dependencies.
     */
    public static final class FieldError {

        private final String field;
        private final Object rejectedValue;
        private final String message;

        /**
         * Creates a {@code FieldError}.
         *
         * @param field         the field name that failed (e.g. "percentage")
         * @param rejectedValue the value that was rejected (may be {@code null})
         * @param message       human-readable reason for rejection
         */
        public FieldError(String field, Object rejectedValue, String message) {
            this.field = field;
            this.rejectedValue = rejectedValue;
            this.message = message;
        }

        /** @return the field name */
        public String getField() {
            return field;
        }

        /** @return the value that was rejected */
        public Object getRejectedValue() {
            return rejectedValue;
        }

        /** @return the human-readable rejection reason */
        public String getMessage() {
            return message;
        }

        @Override
        public String toString() {
            return "FieldError{field='" + field
                    + "', rejectedValue=" + rejectedValue
                    + ", message='" + message + "'}";
        }
    }
}
