package com.darts.core.service.impl;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.domain.SetAsideApplication.Status;
import com.darts.core.dto.ApplicationFilterRequest;
import com.darts.core.domain.FundingRound;
import com.darts.core.repository.FundingRoundRepository;
import com.darts.core.repository.SetAsideAllocationRepository;
import com.darts.core.repository.SetAsideApplicationRepository;
import com.darts.core.service.SetAsideApplicationService;
import com.darts.core.spec.SetAsideApplicationSpecification;
import com.darts.metadata.constants.AppConstants;
import com.darts.metadata.constants.ErrorCodes;
import com.darts.metadata.exception.ApplicationException;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Default implementation of {@link SetAsideApplicationService}.
 *
 * <p>All public methods are transactional: read-only operations use
 * {@code @Transactional(readOnly = true)} for optimal performance;
 * mutating operations use the default (read-write) transaction.
 *
 * <p>{@link #findWithFilters} uses Spring Data Specifications to generate
 * a single efficient SQL query — no N+1 selects are triggered.
 *
 * <p>This class must NOT be referenced by any web-layer class through its
 * concrete type — depend only on the {@link SetAsideApplicationService}
 * interface.
 */
@Service
@Transactional
public class SetAsideApplicationServiceImpl implements SetAsideApplicationService {

    /** Statuses from which an application can be withdrawn. */
    private static final Set<Status> WITHDRAWABLE_STATUSES =
            Collections.unmodifiableSet(EnumSet.of(Status.DRAFT, Status.SUBMITTED));

    /** Terminal statuses — no further transitions are allowed. */
    private static final Set<Status> CLOSED_STATUSES =
            Collections.unmodifiableSet(
                    EnumSet.of(Status.APPROVED, Status.REJECTED, Status.WITHDRAWN));

    /** Allowed sort field names — guards against injection via the sort parameter. */
    private static final Set<String> ALLOWED_SORT_FIELDS = Collections.unmodifiableSet(
            new java.util.HashSet<>(Arrays.asList(
                    "id", "memberId", "institutionName", "totalAmount",
                    "fiscalYear", "status", "submissionDate", "createdAt")));

    private final SetAsideApplicationRepository applicationRepository;
    private final SetAsideAllocationRepository  allocationRepository;
    private final FundingRoundRepository         fundingRoundRepository;

    /**
     * Constructor injection keeps the class testable without a Spring context.
     *
     * @param applicationRepository JPA repository for applications
     * @param allocationRepository  JPA repository for allocations
     */
    public SetAsideApplicationServiceImpl(
            SetAsideApplicationRepository applicationRepository,
            SetAsideAllocationRepository  allocationRepository,
            FundingRoundRepository         fundingRoundRepository) {
        this.applicationRepository = applicationRepository;
        this.allocationRepository  = allocationRepository;
        this.fundingRoundRepository = fundingRoundRepository;
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Optional<SetAsideApplication> findById(Long id) {
        return applicationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SetAsideApplication> findByIdWithAllocations(Long id) {
        return applicationRepository.findByIdWithAllocations(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SetAsideApplication> findByMemberId(String memberId) {
        return applicationRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SetAsideApplication> findByMemberIdAndFiscalYear(String memberId, Integer fiscalYear) {
        return applicationRepository.findByMemberIdAndFiscalYear(memberId, fiscalYear);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetAsideApplication> findByStatus(Status status, Pageable pageable) {
        return applicationRepository.findByStatus(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SetAsideApplication> findAll(Pageable pageable) {
        return applicationRepository.findAll(pageable);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Builds a composite JPA {@link Specification} from the filter
     * request, resolves a safe {@link Sort} (rejecting unknown field names),
     * clamps the page size to {@code AppConstants.MAX_PAGE_SIZE}, then
     * delegates to {@code JpaSpecificationExecutor#findAll(Specification, Pageable)}.
     *
     * <p>Because the allocations collection is {@code LAZY}, this query
     * returns only the application rows — no N+1 issue.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<SetAsideApplication> findWithFilters(ApplicationFilterRequest filter) {
        // Clamp page size
        int size = Math.min(
                Math.max(filter.getSize(), 1),
                AppConstants.MAX_PAGE_SIZE);
        int page = Math.max(filter.getPage(), 0);

        // Validate and resolve sort field
        String sortField = ALLOWED_SORT_FIELDS.contains(filter.getSortBy())
                ? filter.getSortBy()
                : "createdAt";

        Sort.Direction direction = "ASC".equalsIgnoreCase(filter.getSortDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        Specification<SetAsideApplication> spec = SetAsideApplicationSpecification.from(filter);
        return applicationRepository.findAll(spec, pageable);
    }
    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveApplication(String memberId, Integer fiscalYear) {
        return applicationRepository.existsActiveApplicationForMemberAndYear(memberId, fiscalYear);
    }

    // ------------------------------------------------------------------
    // Commands
    // ------------------------------------------------------------------

    @Override
    public SetAsideApplication createApplication(String memberId,
                                                  String institutionName,
                                                  BigDecimal totalAmount,
                                                  BigDecimal setAsidePercentage,
                                                  Integer fiscalYear,
                                                  String notes,
                                                  Long fundingRoundId,
                                                  String projectName) {
        validatePercentage(setAsidePercentage, "setAsidePercentage");
        validatePositiveAmount(totalAmount, "totalAmount");
        validateFiscalYear(fiscalYear);

        SetAsideApplication app = new SetAsideApplication(
                memberId, institutionName, totalAmount, setAsidePercentage, fiscalYear);

        String finalNotes = notes;
        if (fundingRoundId != null) {
            fundingRoundRepository.findById(fundingRoundId)
                    .ifPresent(app::setFundingRound);
            
            // Requirement: Add a record saying "New reservation is created from the associated funding round"
            String creationMsg = "New reservation is created from the associated funding round";
            if (finalNotes == null || finalNotes.trim().isEmpty()) {
                finalNotes = creationMsg;
            } else if (!finalNotes.contains(creationMsg)) {
                finalNotes = creationMsg + ". " + finalNotes;
            }
        }

        if (projectName != null && !projectName.trim().isEmpty()) {
            if (finalNotes == null) finalNotes = "";
            finalNotes = "Project Name: " + projectName + (finalNotes.isEmpty() ? "" : ". " + finalNotes);
        }

        if (finalNotes != null && !finalNotes.trim().isEmpty()) {
            app.setNotes(finalNotes);
        }

        // Auto-add default allocation for set-aside program
        SetAsideAllocation defaultAllocation = new SetAsideAllocation(
                "SET-ASIDE",
                "Set-Aside General Allocation",
                totalAmount,
                BigDecimal.valueOf(100));
        app.addAllocation(defaultAllocation);

        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication submitApplication(Long id, LocalDate submissionDate) {
        SetAsideApplication app = requireById(id);
        requireStatus(app, Status.DRAFT, ErrorCodes.APPLICATION_ALREADY_SUBMITTED);

        app.setStatus(Status.SUBMITTED);
        app.setSubmissionDate(submissionDate != null ? submissionDate : LocalDate.now());
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication markUnderReview(Long id) {
        SetAsideApplication app = requireById(id);
        requireStatus(app, Status.SUBMITTED, ErrorCodes.INVALID_STATUS_TRANSITION);

        app.setStatus(Status.UNDER_REVIEW);
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication approveApplication(Long id, String notes) {
        SetAsideApplication app = requireById(id);
        requireOneOfStatuses(app,
                EnumSet.of(Status.SUBMITTED, Status.UNDER_REVIEW),
                ErrorCodes.INVALID_STATUS_TRANSITION);

        app.setStatus(Status.APPROVED);
        applyNotes(app, notes);
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication rejectApplication(Long id, String notes) {
        SetAsideApplication app = requireById(id);
        requireOneOfStatuses(app,
                EnumSet.of(Status.SUBMITTED, Status.UNDER_REVIEW),
                ErrorCodes.INVALID_STATUS_TRANSITION);

        app.setStatus(Status.REJECTED);
        applyNotes(app, notes);
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication withdrawApplication(Long id, String notes) {
        SetAsideApplication app = requireById(id);
        if (!WITHDRAWABLE_STATUSES.contains(app.getStatus())) {
            throw new ApplicationException(
                    String.format(
                            "Application %d cannot be withdrawn from status %s.",
                            id, app.getStatus()),
                    ErrorCodes.INVALID_STATUS_TRANSITION,
                    422);
        }
        app.setStatus(Status.WITHDRAWN);
        applyNotes(app, notes);
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication updateApplication(Long id,
                                                  String institutionName,
                                                  BigDecimal totalAmount,
                                                  BigDecimal setAsidePercentage,
                                                  Integer fiscalYear,
                                                  String notes) {
        SetAsideApplication app = requireById(id);
        requireStatus(app, Status.DRAFT, ErrorCodes.APPLICATION_CLOSED);

        validatePercentage(setAsidePercentage, "setAsidePercentage");
        validatePositiveAmount(totalAmount, "totalAmount");
        validateFiscalYear(fiscalYear);

        if (!app.getFiscalYear().equals(fiscalYear) && applicationRepository.existsByMemberIdAndFiscalYear(app.getMemberId(), fiscalYear)) {
             throw new ValidationException(
                    "An application already exists for member " + app.getMemberId() + " in fiscal year " + fiscalYear,
                    Collections.singletonList(new ValidationException.FieldError("fiscalYear", fiscalYear, "Duplicate application")));
        }

        app.setInstitutionName(institutionName);
        app.setTotalAmount(totalAmount);
        app.setSetAsidePercentage(setAsidePercentage);
        app.setFiscalYear(fiscalYear);
        app.setNotes(notes);

        // Sync default allocation with updated total amount
        app.clearAllocations();
        SetAsideAllocation defaultAllocation = new SetAsideAllocation(
                "SET-ASIDE",
                "Set-Aside General Allocation",
                totalAmount,
                BigDecimal.valueOf(100));
        app.addAllocation(defaultAllocation);

        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication addAllocation(Long applicationId,
                                              String programmeCode,
                                              String programmeName,
                                              BigDecimal allocatedAmount,
                                              BigDecimal allocationPercentage,
                                              String description) {
        SetAsideApplication app = requireById(applicationId);
        requireStatus(app, Status.DRAFT, ErrorCodes.APPLICATION_CLOSED);

        validatePercentage(allocationPercentage, "allocationPercentage");
        validatePositiveAmount(allocatedAmount, "allocatedAmount");

        BigDecimal currentTotal = app.getAllocations().stream()
                .map(SetAsideAllocation::getAllocatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal newTotal = currentTotal.add(allocatedAmount);
        if (newTotal.compareTo(app.getTotalAmount()) > 0) {
            throw new ValidationException(
                "Total allocated amount exceeds application limit",
                ErrorCodes.INSUFFICIENT_BALANCE,
                Collections.singletonList(
                    new ValidationException.FieldError(
                        "allocatedAmount",
                        allocatedAmount,
                        "Exceeds available balance of " + app.getTotalAmount().subtract(currentTotal))
                )
            );
        }

        SetAsideAllocation allocation = new SetAsideAllocation(
                programmeCode,
                programmeName,
                allocatedAmount,
                allocationPercentage);
        if (description != null && !description.trim().isEmpty()) {
            allocation.setDescription(description);
        }
        app.addAllocation(allocation);
        return applicationRepository.save(app);
    }

    @Override
    public SetAsideApplication removeAllocation(Long applicationId, Long allocationId) {
        SetAsideApplication app = requireById(applicationId);
        requireStatus(app, Status.DRAFT, ErrorCodes.APPLICATION_CLOSED);

        // Verify allocation belongs to application before removing
        SetAsideAllocation target = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("SetAsideAllocation", allocationId));
        
        if (target.getApplication() == null || !target.getApplication().getId().equals(applicationId)) {
             throw new ValidationException(
                    "Allocation " + allocationId + " does not belong to application " + applicationId,
                    Collections.singletonList(new ValidationException.FieldError("allocationId", allocationId, "ownership mismatch")));
        }

        app.removeAllocation(target);
        return applicationRepository.save(app);
    }

    @Override
    public void deleteApplication(Long id) {
        SetAsideApplication app = requireById(id);
        requireStatus(app, Status.DRAFT, ErrorCodes.APPLICATION_CLOSED);
        applicationRepository.delete(app);
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    private SetAsideApplication requireById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SetAsideApplication", id));
    }

    private void requireStatus(SetAsideApplication app,
                                Status required,
                                String errorCode) {
        if (app.getStatus() != required) {
            throw new ApplicationException(
                    String.format(
                            "Application %d must be in status %s but is %s.",
                            app.getId(), required, app.getStatus()),
                    errorCode,
                    422);
        }
    }

    private void requireOneOfStatuses(SetAsideApplication app,
                                       Set<Status> allowed,
                                       String errorCode) {
        if (!allowed.contains(app.getStatus())) {
            throw new ApplicationException(
                    String.format(
                            "Application %d has status %s which does not allow this transition.",
                            app.getId(), app.getStatus()),
                    errorCode,
                    422);
        }
    }

    private void validatePercentage(BigDecimal value, String fieldName) {
        if (value == null
                || value.compareTo(BigDecimal.valueOf(AppConstants.MIN_SET_ASIDE_PERCENTAGE)) < 0
                || value.compareTo(BigDecimal.valueOf(AppConstants.MAX_SET_ASIDE_PERCENTAGE)) > 0) {
            throw new ValidationException(
                    "Invalid percentage value for field: " + fieldName,
                    Collections.singletonList(
                            new ValidationException.FieldError(
                                    fieldName,
                                    value,
                                    "must be between 0 and 100")));
        }
    }

    private void validatePositiveAmount(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(
                    "Amount must be positive for field: " + fieldName,
                    Collections.singletonList(
                            new ValidationException.FieldError(
                                    fieldName,
                                    value,
                                    "must be a positive monetary amount")));
        }
    }

    private void validateFiscalYear(Integer fiscalYear) {
        int currentYear = LocalDate.now().getYear();
        if (fiscalYear == null || fiscalYear < currentYear - 5 || fiscalYear > currentYear + 5) {
            throw new ValidationException(
                    "Invalid fiscal year: " + fiscalYear,
                    Collections.singletonList(
                            new ValidationException.FieldError(
                                    "fiscalYear",
                                    fiscalYear,
                                    "must be within 5 years of the current year")));
        }
    }

    private void applyNotes(SetAsideApplication app, String notes) {
        if (notes != null && !notes.trim().isEmpty()) {
            app.setNotes(notes);
        }
    }
}
