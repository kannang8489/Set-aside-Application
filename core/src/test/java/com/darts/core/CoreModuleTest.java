package com.darts.core;

import com.darts.metadata.constants.AppConstants;
import com.darts.metadata.constants.ErrorCodes;
import com.darts.metadata.dto.BaseResponseDto;
import com.darts.metadata.dto.ErrorResponseDto;
import com.darts.metadata.dto.PagedResponseDto;
import com.darts.metadata.exception.ApplicationException;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Smoke-tests that verify the core module can import and use every
 * public type from the metadata module at compile-time and runtime.
 */
class CoreModuleTest {

    // -----------------------------------------------------------------------
    // AppConstants
    // -----------------------------------------------------------------------

    @Test
    void appConstants_apiBasePathIsCorrect() {
        assertEquals("/api/v1", AppConstants.API_BASE_PATH,
                "API base path must be /api/v1");
    }

    @Test
    void appConstants_pagingDefaultsArePositive() {
        assertTrue(AppConstants.DEFAULT_PAGE_SIZE > 0,
                "Default page size must be positive");
        assertTrue(AppConstants.MAX_PAGE_SIZE >= AppConstants.DEFAULT_PAGE_SIZE,
                "Max page size must be >= default page size");
    }

    @Test
    void appConstants_setAsideRangeIsValid() {
        assertTrue(AppConstants.MIN_SET_ASIDE_PERCENTAGE >= 0.0);
        assertTrue(AppConstants.MAX_SET_ASIDE_PERCENTAGE <= 100.0);
        assertTrue(AppConstants.MIN_SET_ASIDE_PERCENTAGE
                        < AppConstants.MAX_SET_ASIDE_PERCENTAGE,
                "Min must be strictly less than max");
    }

    // -----------------------------------------------------------------------
    // ErrorCodes
    // -----------------------------------------------------------------------

    @Test
    void errorCodes_allCodesAreNonEmpty() {
        assertFalse(isBlank(ErrorCodes.RESOURCE_NOT_FOUND));
        assertFalse(isBlank(ErrorCodes.VALIDATION_FAILED));
        assertFalse(isBlank(ErrorCodes.ACCESS_DENIED));
        assertFalse(isBlank(ErrorCodes.INTERNAL_SERVER_ERROR));
        assertFalse(isBlank(ErrorCodes.DUPLICATE_RESOURCE));
        assertFalse(isBlank(ErrorCodes.INVALID_SET_ASIDE_PERCENTAGE));
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    // -----------------------------------------------------------------------
    // Exception hierarchy
    // -----------------------------------------------------------------------

    @Test
    void applicationException_storesFieldsCorrectly() {
        ApplicationException ex =
                new ApplicationException("something went wrong",
                        ErrorCodes.INTERNAL_SERVER_ERROR, 500);

        assertEquals("something went wrong", ex.getMessage());
        assertEquals(ErrorCodes.INTERNAL_SERVER_ERROR, ex.getErrorCode());
        assertEquals(500, ex.getHttpStatus());
    }

    @Test
    void resourceNotFoundException_is404() {
        ResourceNotFoundException ex =
                new ResourceNotFoundException("Application", 42L);

        assertEquals(404, ex.getHttpStatus());
        assertEquals(ErrorCodes.RESOURCE_NOT_FOUND, ex.getErrorCode());
        assertEquals("Application", ex.getResourceType());
        assertEquals(42L, ex.getResourceId());
        assertTrue(ex.getMessage().contains("42"));
    }

    @Test
    void validationException_is400WithFieldErrors() {
        List<ValidationException.FieldError> fieldErrors = Collections.singletonList(
                new ValidationException.FieldError("percentage", -1.0,
                        "must be between 0 and 100")
        );
        ValidationException ex = new ValidationException("Request invalid", fieldErrors);

        assertEquals(400, ex.getHttpStatus());
        assertEquals(ErrorCodes.VALIDATION_FAILED, ex.getErrorCode());
        assertEquals(1, ex.getFieldErrors().size());
        assertEquals("percentage", ex.getFieldErrors().get(0).getField());
    }

    // -----------------------------------------------------------------------
    // DTOs
    // -----------------------------------------------------------------------

    @Test
    void baseResponseDto_okFactory() {
        BaseResponseDto<String> response = BaseResponseDto.ok("payload");

        assertTrue(response.isSuccess());
        assertEquals("payload", response.getData());
        assertNotNull(response.getMessage());
    }

    @Test
    void baseResponseDto_failFactory() {
        BaseResponseDto<Void> response = BaseResponseDto.fail("error occurred");

        assertFalse(response.isSuccess());
        assertNull(response.getData());
        assertEquals("error occurred", response.getMessage());
    }

    @Test
    void errorResponseDto_ofFactory() {
        ErrorResponseDto dto = ErrorResponseDto.of(
                ErrorCodes.RESOURCE_NOT_FOUND,
                "Not found",
                "/api/v1/applications/99"
        );

        assertFalse(dto.isSuccess());
        assertEquals(ErrorCodes.RESOURCE_NOT_FOUND, dto.getErrorCode());
        assertNotNull(dto.getTimestamp());
        assertEquals("/api/v1/applications/99", dto.getPath());
    }

    @Test
    void pagedResponseDto_calculatesMetadataCorrectly() {
        PagedResponseDto<String> paged = PagedResponseDto.of(
                java.util.Arrays.asList("a", "b", "c"), 0, 20, 57L);

        assertTrue(paged.isSuccess());
        assertEquals(0, paged.getPage());
        assertEquals(20, paged.getSize());
        assertEquals(57L, paged.getTotalElements());
        assertEquals(3, paged.getTotalPages());
        assertTrue(paged.isFirst());
        assertFalse(paged.isLast());
    }
}
