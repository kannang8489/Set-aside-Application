package com.darts.core.service;

import com.darts.core.domain.SetAsideApplication;
import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.dto.ApplicationFilterRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Primary port (inbound) for all use-cases that operate on
 * {@link SetAsideApplication} aggregates.
 *
 * <p>Follows Hexagonal Architecture: this interface belongs to the
 * {@code core} module and has zero dependencies on the web layer,
 * Spring MVC, or any persistence framework.  The concrete implementation
 * in {@code impl} is the only place where Spring's {@code @Transactional}
 * and repository calls appear.
 *
 * <p>All mutating methods delegate transaction management to the
 * implementation; callers should not open transactions themselves.
 */
public interface SetAsideApplicationService {

    // ------------------------------------------------------------------
    // Queries (read-only)
    // ------------------------------------------------------------------

    /**
     * Retrieves a single application by its primary key.
     *
     * @param id application primary key
     * @return an {@link Optional} containing the application, or empty
     *         if not found
     */
    Optional<SetAsideApplication> findById(Long id);

    /**
     * Retrieves a single application by id, with its allocations
     * eagerly loaded in one query to avoid N+1 selects.
     *
     * @param id application primary key
     * @return an {@link Optional} containing the application with
     *         allocations, or empty if not found
     */
    Optional<SetAsideApplication> findByIdWithAllocations(Long id);

    /**
     * Returns all applications belonging to a given member, newest first.
     *
     * @param memberId the member identifier
     * @return list of applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> findByMemberId(String memberId);

    /**
     * Returns all applications for a specific member and fiscal year.
     *
     * @param memberId   the member identifier
     * @param fiscalYear the four-digit fiscal year
     * @return list of applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> findByMemberIdAndFiscalYear(String memberId, Integer fiscalYear);

    /**
     * Returns a page of applications filtered by lifecycle status.
     *
     * @param status   the status to filter by
     * @param pageable pagination and sorting parameters
     * @return page of matching applications
     */
    Page<SetAsideApplication> findByStatus(SetAsideApplication.Status status, Pageable pageable);

    /**
     * Returns all applications (paged).
     *
     * @param pageable pagination and sorting parameters
     * @return page of all applications
     */
    Page<SetAsideApplication> findAll(Pageable pageable);

    /**
     * Performs dynamic filtering, sorting, and pagination using a
     * {@link ApplicationFilterRequest}.  Generates efficient SQL via
     * Spring Data Specifications — no N+1 queries are issued.
     *
     * @param filter parameters for filtering, sorting, and pagination;
     *               any null field means "no filter" on that attribute
     * @return page of matching applications
     */
    Page<SetAsideApplication> findWithFilters(ApplicationFilterRequest filter);

    /**
     * Checks whether the given member already has an active (non-DRAFT)
     * application for the specified fiscal year.
     *
     * @param memberId   the member identifier
     * @param fiscalYear the fiscal year to check
     * @return {@code true} if an active application exists
     */
    boolean hasActiveApplication(String memberId, Integer fiscalYear);

    // ------------------------------------------------------------------
    // Commands (mutating)
    // ------------------------------------------------------------------

    /**
     * Creates and persists a new application in {@code DRAFT} status.
     *
     * @param memberId           applicant member identifier
     * @param institutionName    applicant institution name
     * @param totalAmount        total set-aside amount in USD
     * @param setAsidePercentage requested set-aside percentage (0–100)
     * @param fiscalYear         target fiscal year
     * @param notes              optional free-text notes; may be {@code null}
     * @return the persisted application with its generated id
     */
    SetAsideApplication createApplication(String memberId,
                                          String institutionName,
                                          BigDecimal totalAmount,
                                          BigDecimal setAsidePercentage,
                                          Integer fiscalYear,
                                          String notes,
                                          Long fundingRoundId,
                                          String projectName);

    /**
     * Submits a DRAFT application, setting its status to SUBMITTED and
     * recording the submission date.
     *
     * @param id             application primary key
     * @param submissionDate the date of submission
     * @return the updated application
     */
    SetAsideApplication submitApplication(Long id, LocalDate submissionDate);

    /**
     * Transitions the application status to UNDER_REVIEW.
     *
     * @param id application primary key
     * @return the updated application
     */
    SetAsideApplication markUnderReview(Long id);

    /**
     * Approves the application, transitioning its status to APPROVED.
     *
     * @param id    application primary key
     * @param notes optional reviewer notes
     * @return the updated application
     */
    SetAsideApplication approveApplication(Long id, String notes);

    /**
     * Rejects the application, transitioning its status to REJECTED.
     *
     * @param id    application primary key
     * @param notes optional rejection reason
     * @return the updated application
     */
    SetAsideApplication rejectApplication(Long id, String notes);

    /**
     * Withdraws the application, transitioning its status to WITHDRAWN.
     * Only DRAFT and SUBMITTED applications may be withdrawn.
     *
     * @param id    application primary key
     * @param notes optional withdrawal reason
     * @return the updated application
     */
    SetAsideApplication withdrawApplication(Long id, String notes);

    /**
     * Updates mutable fields of a DRAFT application.
     *
     * @param id                 application primary key
     * @param institutionName    updated institution name
     * @param totalAmount        updated total amount
     * @param setAsidePercentage updated set-aside percentage
     * @param fiscalYear         updated fiscal year
     * @param notes              updated notes
     * @return the updated application
     */
    SetAsideApplication updateApplication(Long id,
                                          String institutionName,
                                          BigDecimal totalAmount,
                                          BigDecimal setAsidePercentage,
                                          Integer fiscalYear,
                                          String notes);

    /**
     * Adds an allocation line item to an existing DRAFT application.
     *
     * @param applicationId      parent application primary key
     * @param programmeCode      programme/category code
     * @param programmeName      programme display name
     * @param allocatedAmount    monetary amount allocated in USD
     * @param allocationPercentage percentage of the total amount
     * @param description        optional description
     * @return the updated parent application
     */
    SetAsideApplication addAllocation(Long applicationId,
                                       String programmeCode,
                                       String programmeName,
                                       BigDecimal allocatedAmount,
                                       BigDecimal allocationPercentage,
                                       String description);

    /**
     * Removes an allocation line item from an existing DRAFT application.
     *
     * @param applicationId  parent application primary key
     * @param allocationId   allocation primary key to remove
     * @return the updated parent application
     */
    SetAsideApplication removeAllocation(Long applicationId, Long allocationId);

    /**
     * Permanently deletes a DRAFT application and all its allocations.
     *
     * @param id application primary key
     */
    void deleteApplication(Long id);
}
