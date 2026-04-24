package com.darts.core.service.impl;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.repository.SetAsideAllocationRepository;
import com.darts.core.repository.SetAsideApplicationRepository;
import com.darts.core.service.SetAsideAllocationService;
import com.darts.metadata.constants.AppConstants;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link SetAsideAllocationService}.
 *
 * <p>Read-only operations are annotated with
 * {@code @Transactional(readOnly = true)} for performance.
 * All mutating operations run in a default read-write transaction.
 *
 * <p>Concrete type must not be referenced by the web layer — depend
 * only on the {@link SetAsideAllocationService} interface.
 */
@Service
@Transactional
public class SetAsideAllocationServiceImpl implements SetAsideAllocationService {

    private final SetAsideAllocationRepository  allocationRepository;
    private final SetAsideApplicationRepository applicationRepository;

    /**
     * Constructor injection — enables instantiation in unit tests without
     * a Spring application context.
     *
     * @param allocationRepository  JPA repository for allocations
     * @param applicationRepository JPA repository for applications
     */
    public SetAsideAllocationServiceImpl(
            SetAsideAllocationRepository  allocationRepository,
            SetAsideApplicationRepository applicationRepository) {
        this.allocationRepository  = allocationRepository;
        this.applicationRepository = applicationRepository;
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Optional<SetAsideAllocation> findById(Long id) {
        return allocationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SetAsideAllocation> findByApplicationId(Long applicationId) {
        return allocationRepository.findByApplicationIdOrderByProgrammeCodeAsc(applicationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SetAsideAllocation> findByProgrammeCode(String programmeCode) {
        return allocationRepository.findByProgrammeCode(programmeCode);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumAllocatedAmount(Long applicationId) {
        BigDecimal sum = allocationRepository.sumAllocatedAmountByApplicationId(applicationId);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    // ------------------------------------------------------------------
    // Commands
    // ------------------------------------------------------------------

    @Override
    public SetAsideAllocation updateAllocation(Long id,
                                               String programmeCode,
                                               String programmeName,
                                               BigDecimal allocatedAmount,
                                               BigDecimal allocationPercentage,
                                               String description) {
        SetAsideAllocation allocation = allocationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SetAsideAllocation", id));

        // Guard: only allow edits while the parent application is DRAFT
        SetAsideApplication parent = allocation.getApplication();
        if (parent == null || parent.getStatus() != SetAsideApplication.Status.DRAFT) {
            throw new ValidationException(
                    "Allocation can only be modified when the parent application is in DRAFT status.");
        }

        validatePercentage(allocationPercentage, "allocationPercentage");
        validatePositiveAmount(allocatedAmount, "allocatedAmount");

        allocation.setProgrammeCode(programmeCode);
        allocation.setProgrammeName(programmeName);
        allocation.setAllocatedAmount(allocatedAmount);
        allocation.setAllocationPercentage(allocationPercentage);
        allocation.setDescription(description);

        return allocationRepository.save(allocation);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean validateAllocationTotal(Long applicationId) {
        SetAsideApplication app = applicationRepository.findByIdWithAllocations(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("SetAsideApplication", applicationId));

        BigDecimal allocated = allocationRepository
                .sumAllocatedAmountByApplicationId(applicationId);
        if (allocated == null) {
            return true;
        }
        return allocated.compareTo(app.getTotalAmount()) <= 0;
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    private void validatePercentage(BigDecimal value, String fieldName) {
        if (value == null
                || value.compareTo(BigDecimal.valueOf(AppConstants.MIN_SET_ASIDE_PERCENTAGE)) < 0
                || value.compareTo(BigDecimal.valueOf(AppConstants.MAX_SET_ASIDE_PERCENTAGE)) > 0) {
            throw new ValidationException(
                    "Invalid percentage value for field: " + fieldName,
                    Collections.singletonList(
                            new ValidationException.FieldError(
                                    fieldName, value, "must be between 0 and 100")));
        }
    }

    private void validatePositiveAmount(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "Amount must be positive for field: " + fieldName,
                    Collections.singletonList(
                            new ValidationException.FieldError(
                                    fieldName, value, "must be a positive monetary amount")));
        }
    }
}
