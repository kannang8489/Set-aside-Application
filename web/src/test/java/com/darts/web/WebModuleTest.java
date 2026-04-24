package com.darts.web;

import com.darts.metadata.constants.AppConstants;
import com.darts.metadata.constants.ErrorCodes;
import com.darts.metadata.dto.BaseResponseDto;
import com.darts.metadata.dto.ErrorResponseDto;
import com.darts.metadata.dto.PagedResponseDto;
import com.darts.metadata.exception.ApplicationException;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Smoke-tests that verify the web module can import and use every
 * public type from the metadata module at compile-time and runtime.
 *
 * <p>The web module depends on {@code :metadata} both directly and
 * transitively (via {@code :core}); these tests confirm both paths.
 */
class WebModuleTest {

    // -----------------------------------------------------------------------
    // AppConstants — confirm web layer can read global config values
    // -----------------------------------------------------------------------

    @Test
    void appConstants_apiVersionAndPath() {
        assertEquals("v1", AppConstants.API_VERSION);
        assertEquals("/api/v1", AppConstants.API_BASE_PATH);
    }

    @Test
    void appConstants_httpHeaderNamesArePresent() {
        assertFalse(isBlank(AppConstants.AUTH_HEADER));
        assertFalse(isBlank(AppConstants.BEARER_PREFIX));
        assertFalse(isBlank(AppConstants.CORRELATION_ID_HEADER));
    }

    @Test
    void appConstants_defaultCurrencyIsUSD() {
        assertEquals("USD", AppConstants.DEFAULT_CURRENCY);
    }

    // -----------------------------------------------------------------------
    // ErrorCodes — confirm web layer can reference codes for handlers
    // -----------------------------------------------------------------------

    @Test
    void errorCodes_domainSpecificCodesExist() {
        assertFalse(isBlank(ErrorCodes.INVALID_SET_ASIDE_PERCENTAGE));
        assertFalse(isBlank(ErrorCodes.APPLICATION_ALREADY_SUBMITTED));
        assertFalse(isBlank(ErrorCodes.APPLICATION_CLOSED));
        assertFalse(isBlank(ErrorCodes.INVALID_FISCAL_YEAR));
        assertFalse(isBlank(ErrorCodes.INSUFFICIENT_BALANCE));
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    // -----------------------------------------------------------------------
    // Exception hierarchy — simulate what a global exception handler does
    // -----------------------------------------------------------------------

    @Test
    void globalExceptionHandler_canHandleApplicationException() {
        ApplicationException ex =
                new ApplicationException("test error", ErrorCodes.INTERNAL_SERVER_ERROR, 500);

        // Simulates: web layer reads errorCode to build ErrorResponseDto
        ErrorResponseDto dto = ErrorResponseDto.of(
                ex.getErrorCode(),
                ex.getMessage(),
                AppConstants.API_BASE_PATH + "/test"
        );

        assertFalse(dto.isSuccess());
        assertEquals(ErrorCodes.INTERNAL_SERVER_ERROR, dto.getErrorCode());
        assertEquals("test error", dto.getMessage());
    }

    @Test
    void globalExceptionHandler_canHandleResourceNotFoundException() {
        ResourceNotFoundException ex =
                new ResourceNotFoundException("SetAsideApplication", 7L);

        ErrorResponseDto dto = ErrorResponseDto.of(
                ex.getErrorCode(),
                ex.getMessage(),
                AppConstants.API_BASE_PATH + "/applications/7"
        );

        assertEquals(404, ex.getHttpStatus());
        assertEquals(ErrorCodes.RESOURCE_NOT_FOUND, dto.getErrorCode());
    }

    @Test
    void globalExceptionHandler_canHandleValidationException() {
        ValidationException ex = new ValidationException(
                "Validation failed",
                Collections.singletonList(new ValidationException.FieldError(
                        "amount", 0, "must be greater than 0"))
        );

        assertEquals(400, ex.getHttpStatus());
        assertEquals(1, ex.getFieldErrors().size());
        assertEquals("amount", ex.getFieldErrors().get(0).getField());
    }

    // -----------------------------------------------------------------------
    // DTOs — confirm web layer builds and consumes response envelopes
    // -----------------------------------------------------------------------

    @Test
    void baseResponseDto_webLayerCanBuildSuccessResponse() {
        String payload = "application-data";
        BaseResponseDto<String> response = BaseResponseDto.ok(payload, "Fetched successfully.");

        assertTrue(response.isSuccess());
        assertEquals(payload, response.getData());
        assertEquals("Fetched successfully.", response.getMessage());
    }

    @Test
    void pagedResponseDto_webLayerCanBuildPagedResponse() {
        List<String> items = Arrays.asList("item-1", "item-2");
        PagedResponseDto<String> paged = PagedResponseDto.of(items, 1, 10, 25L);

        assertEquals(1, paged.getPage());
        assertEquals(10, paged.getSize());
        assertEquals(25L, paged.getTotalElements());
        assertEquals(3, paged.getTotalPages());
        assertFalse(paged.isFirst());
        assertFalse(paged.isLast());
        assertEquals(2, paged.getData().size());
    }

    @Test
    void errorResponseDto_webLayerCanBuildDetailedErrorResponse() {
        List<String> details = Arrays.asList("field 'name' is required", "field 'amount' must be > 0");
        ErrorResponseDto dto = ErrorResponseDto.of(
                ErrorCodes.VALIDATION_FAILED,
                "Request validation failed",
                "/api/v1/applications",
                details
        );

        assertFalse(dto.isSuccess());
        assertEquals(2, dto.getErrors().size());
        assertEquals(ErrorCodes.VALIDATION_FAILED, dto.getErrorCode());
    }

    // -----------------------------------------------------------------------
    // Utility class guard — confirm constants classes are non-instantiable
    // -----------------------------------------------------------------------

    @Test
    void appConstants_constructorThrows() {
        assertThrows(UnsupportedOperationException.class, () -> {
            try {
                Constructor<AppConstants> ctor = AppConstants.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                ctor.newInstance();
            } catch (java.lang.reflect.InvocationTargetException ite) {
                throw ite.getCause();
            }
        });
    }

    @Test
    void errorCodes_constructorThrows() {
        assertThrows(UnsupportedOperationException.class, () -> {
            try {
                Constructor<ErrorCodes> ctor = ErrorCodes.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                ctor.newInstance();
            } catch (java.lang.reflect.InvocationTargetException ite) {
                throw ite.getCause();
            }
        });
    }

    // -----------------------------------------------------------------------
    // Module bootstrap smoke-test (kept from original)
    // -----------------------------------------------------------------------

    @Test
    void moduleCompilesSuccessfully() {
        assertTrue(true, "web module smoke-test passed");
    }
}
